package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Caracteristica;
import br.com.flyrpg.regras.dnd5e.Concede;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class FormatoDeSubclasse implements FormatoDeConteudo {

    private final ConversorDeDados conversor;

    public FormatoDeSubclasse(ConversorDeDados conversor) {
        this.conversor = conversor;
    }

    @Override
    public TipoDeConteudo tipo() {
        return TipoDeConteudo.SUBCLASSE;
    }

    @Override
    public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
        Subclasse subclasse = conversor.paraRegra("", nome, dados, Subclasse.class);
        List<String> erros = subclasse.erros();
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return conversor.paraDados(subclasse);
    }

    @Override
    public Set<String> magiasCitadas(Map<String, Object> dados) {
        Subclasse subclasse = conversor.paraRegra("", "", dados, Subclasse.class);
        Set<String> citadas = new HashSet<>();
        subclasse.magias().values().forEach(citadas::addAll);
        for (Caracteristica c : subclasse.caracteristicas()) {
            citar(c, citadas);
            if (c.escolha() != null) {
                c.escolha().opcoes().forEach(o -> citar(o, citadas));
            }
        }
        return citadas;
    }

    private static void citar(Concede algo, Set<String> citadas) {
        algo.magias().values().forEach(citadas::addAll);
        citadas.addAll(algo.aVontade());
    }

    @Override
    public Map<String, Object> mostrar(Map<String, Object> dados) {
        Map<String, Object> visao = new LinkedHashMap<>(dados);
        Classes.porCodigo((String) dados.get("classe")).ifPresent(c -> visao.put("nomeDaClasse", c.nome()));
        return visao;
    }
}
