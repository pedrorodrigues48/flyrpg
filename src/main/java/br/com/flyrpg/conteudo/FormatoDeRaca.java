package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FormatoDeRaca implements FormatoDeConteudo {

    private final ConversorDeDados conversor;

    public FormatoDeRaca(ConversorDeDados conversor) {
        this.conversor = conversor;
    }

    @Override
    public TipoDeConteudo tipo() {
        return TipoDeConteudo.RACA;
    }

    @Override
    public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
        Raca raca = conversor.paraRegra("", nome, dados, Raca.class);
        List<String> erros = raca.erros();
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return conversor.paraDados(raca);
    }

    @Override
    public Map<String, Object> mostrar(Map<String, Object> dados) {
        Map<String, Object> visao = new LinkedHashMap<>(dados);
        visao.put("ensina", conversor.paraRegra("", "", dados, Raca.class).saberes().escritos());
        return visao;
    }
}
