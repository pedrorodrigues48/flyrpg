package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.dnd5e.NivelDeDesafio;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FormatoDeMonstro implements FormatoDeConteudo {

    private final ConversorDeDados conversor;

    public FormatoDeMonstro(ConversorDeDados conversor) {
        this.conversor = conversor;
    }

    @Override
    public TipoDeConteudo tipo() {
        return TipoDeConteudo.MONSTRO;
    }

    @Override
    public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
        Monstro monstro = conversor.paraRegra("", nome, dados, Monstro.class);
        List<String> erros = monstro.erros();
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return conversor.paraDados(monstro);
    }

    @Override
    public Map<String, Object> mostrar(Map<String, Object> dados) {
        Map<String, Object> visao = new LinkedHashMap<>(dados);
        visao.put("xp", NivelDeDesafio.xp((String) dados.get("nd")));
        return visao;
    }
}
