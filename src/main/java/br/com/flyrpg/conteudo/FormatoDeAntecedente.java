package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FormatoDeAntecedente implements FormatoDeConteudo {

    private final ConversorDeDados conversor;

    public FormatoDeAntecedente(ConversorDeDados conversor) {
        this.conversor = conversor;
    }

    @Override
    public TipoDeConteudo tipo() {
        return TipoDeConteudo.ANTECEDENTE;
    }

    @Override
    public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
        Antecedente antecedente = conversor.paraRegra("", nome, dados, Antecedente.class);
        List<String> erros = antecedente.erros();
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return conversor.paraDados(antecedente);
    }

    @Override
    public Map<String, Object> mostrar(Map<String, Object> dados) {
        Map<String, Object> visao = new LinkedHashMap<>(dados);
        visao.put("ensina", conversor.paraRegra("", "", dados, Antecedente.class).saberes().escritos());
        return visao;
    }
}
