package br.com.flyrpg.comum;

import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;

/**
 * Pega os erros que escapam dos controllers e devolve sempre o mesmo formato,
 * o "problem+json" (RFC 9457): { "status", "title", "detail", ... }.
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ErroDaApi.class)
    ProblemDetail erroDaApi(ErroDaApi erro) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(erro.status(), erro.getMessage());
        problema.setTitle(erro.titulo());
        return problema;
    }

    /** 422: o pedido chegou certo, mas quebra uma regra do jogo. Leva todas as regras quebradas. */
    @ExceptionHandler(RegraVioladaException.class)
    ProblemDetail regraViolada(RegraVioladaException erro) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, erro.getMessage());
        problema.setTitle("Regra do jogo");
        problema.setProperty("erros", erro.erros());
        return problema;
    }

    /**
     * 409: o banco desistiu de uma de duas ações que se esperavam em círculo. Nada foi gravado, então
     * dá para repetir. Não deve acontecer, porque todo mundo segura as coisas na mesma ordem.
     */
    @ExceptionHandler(PessimisticLockingFailureException.class)
    ProblemDetail aoMesmoTempo(PessimisticLockingFailureException erro) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Outra pessoa mudou a mesma coisa neste instante. Nada foi gravado: tente de novo");
        problema.setTitle("Ao mesmo tempo");
        return problema;
    }

    /**
     * 409: dois pedidos iguais no mesmo instante (dois cliques em "Criar conta" ou em "Começar combate").
     * Os dois viram que ainda não existia, e o banco só deixou o primeiro. Qualquer outra recusa do banco é erro nosso.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail repetido(DataIntegrityViolationException erro) {
        if (!(erro.getCause() instanceof ConstraintViolationException recusa)
                || recusa.getKind() != ConstraintViolationException.ConstraintKind.UNIQUE) {
            throw erro;
        }
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Isso acabou de ser feito por outro pedido. Atualize a página");
        problema.setTitle("Já existe");
        return problema;
    }

    /** 400: as regras recusam valores impossíveis (ex.: "1d0", nível 21) com IllegalArgumentException. */
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail valorImpossivel(IllegalArgumentException erro) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erro.getMessage());
        problema.setTitle("Valor inválido");
        return problema;
    }

    /** 400 com a lista de campos errados: { "campos": { "email": "E-mail inválido" } }. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException erro, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError campo : erro.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        }
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Confira os campos destacados");
        problema.setTitle("Dados inválidos");
        problema.setProperty("campos", campos);
        return ResponseEntity.badRequest().body(problema);
    }

    /** 400 quando o endereço tem um valor impossível, como /personagens/abc. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException erro, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Endereço inválido: " + erro.getValue() + " não serve aqui");
        problema.setTitle("Endereço inválido");
        return ResponseEntity.badRequest().body(problema);
    }

    /** 400 quando o JSON não dá pra ler: diz o motivo, em vez de só "Failed to read request". */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException erro, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "O JSON veio quebrado ou com um campo de tipo errado");
        problema.setTitle("JSON inválido");
        if (erro.getMostSpecificCause() instanceof JacksonException jackson) {
            problema.setProperty("motivo", jackson.getOriginalMessage());
        } else if (erro.getMostSpecificCause() instanceof IllegalArgumentException regra) {
            problema.setProperty("motivo", regra.getMessage());
        }
        return ResponseEntity.badRequest().body(problema);
    }
}
