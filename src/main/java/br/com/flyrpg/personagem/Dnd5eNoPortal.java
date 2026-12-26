package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import br.com.flyrpg.sistema.SistemaDeRpg;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;

/** O D&D 5e respondendo ao portal. */
@Component
public class Dnd5eNoPortal implements SistemaDeRpg {

    private final PersonagemService personagens;

    public Dnd5eNoPortal(PersonagemService personagens) {
        this.personagens = personagens;
    }

    @Override
    public Sistema sistema() {
        return Sistema.DND_5E;
    }

    @Override
    public Resumo resumo(Personagem personagem) {
        PersonagemDnd5e p = PersonagemDnd5e.de(personagem);
        return new Resumo(personagens.racaDe(p).nome(), p.nomeDasClasses(), p.getClasse().codigo(), p.getNivel());
    }

    @Override
    public Vida vida(Personagem personagem) {
        PersonagemDnd5e p = PersonagemDnd5e.de(personagem);
        PontosDeVida pv = p.getPontosDeVida();
        int maximo = p.getCondicoes().pvMaximoCom(personagens.calcularFicha(p).pvMaximo());
        return new Vida(pv.atual(), maximo, pv.temporarios(), FaixaDePv.de(pv.atual(), maximo, pv.morto()));
    }

    @Override
    public int defesa(Personagem personagem) {
        return personagens.calcularFicha(PersonagemDnd5e.de(personagem)).classeDeArmadura();
    }

    @Override
    public int iniciativa(Personagem personagem) {
        return personagens.calcularFicha(PersonagemDnd5e.de(personagem)).iniciativa();
    }

    /** As marcadas, com a exaustão no fim. */
    @Override
    public List<CondicaoMarcada> condicoes(Personagem personagem) {
        Condicoes condicoes = PersonagemDnd5e.de(personagem).getCondicoes();
        List<CondicaoMarcada> lista = new ArrayList<>(Arrays.stream(Condicao.values())
                .filter(condicoes.marcadas()::contains)
                .map(c -> new CondicaoMarcada(c.name(), c.nome()))
                .toList());
        if (condicoes.exaustao() > 0) {
            lista.add(new CondicaoMarcada(null, "Exaustão " + condicoes.exaustao()));
        }
        return lista;
    }
}
