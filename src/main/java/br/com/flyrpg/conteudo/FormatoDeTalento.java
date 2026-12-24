package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Talento;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FormatoDeTalento implements FormatoDeConteudo {

    private final ConversorDeDados conversor;

    public FormatoDeTalento(ConversorDeDados conversor) {
        this.conversor = conversor;
    }

    @Override
    public TipoDeConteudo tipo() {
        return TipoDeConteudo.TALENTO;
    }

    @Override
    public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
        Talento talento = conversor.paraRegra("", nome, dados, Talento.class);
        List<String> erros = talento.erros();
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return conversor.paraDados(talento);
    }

    @Override
    public Map<String, Object> mostrar(Map<String, Object> dados) {
        Talento talento = conversor.paraRegra("", "", dados, Talento.class);
        List<String> pede = new ArrayList<>();
        talento.minimos().forEach((atributo, valor) -> pede.add(atributo.sigla() + " " + valor));
        if (talento.conjura()) {
            pede.add("conjurar uma magia");
        }
        Map<String, Object> visao = new LinkedHashMap<>(dados);
        visao.put("preRequisitos", String.join(", ", pede));
        return visao;
    }
}
