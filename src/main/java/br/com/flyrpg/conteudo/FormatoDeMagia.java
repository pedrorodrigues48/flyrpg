package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class FormatoDeMagia implements FormatoDeConteudo {

    private static final Set<String> QUEM_CONJURA =
            Conjuracoes.todas().stream().map(c -> c.codigoDaClasse()).collect(Collectors.toUnmodifiableSet());

    private final ConversorDeDados conversor;

    public FormatoDeMagia(ConversorDeDados conversor) {
        this.conversor = conversor;
    }

    @Override
    public TipoDeConteudo tipo() {
        return TipoDeConteudo.MAGIA;
    }

    @Override
    public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
        Magia magia = conversor.paraRegra("magia", nome, dados, Magia.class);
        List<String> erros = new ArrayList<>(magia.erros());
        if (!QUEM_CONJURA.containsAll(magia.classes())) {
            erros.add("Só classes que conjuram podem aprender magias");
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return conversor.paraDados(magia);
    }

    @Override
    public Map<String, Object> mostrar(Map<String, Object> dados) {
        return dados;
    }
}
