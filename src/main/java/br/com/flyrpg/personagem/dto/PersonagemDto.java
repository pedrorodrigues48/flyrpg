package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Pericia;
import java.util.Set;
import java.util.TreeSet;

/** O personagem como foi escolhido (sem os números calculados: esses estão na ficha). O sistema diz às telas qual tema usar. */
public record PersonagemDto(Long id, Sistema sistema, String nome, Referencia raca, Referencia classe, Referencia antecedente,
                            int nivel, AtributosDto atributos, Set<Pericia> pericias, int pvAtual) {

    public static PersonagemDto de(Personagem personagem) {
        return new PersonagemDto(personagem.getId(), personagem.getSistema(), personagem.getNome(),
                new Referencia(personagem.getRaca().codigo(), personagem.getRaca().nome()),
                new Referencia(personagem.getClasse().codigo(), personagem.getClasse().nome()),
                new Referencia(personagem.getAntecedente().codigo(), personagem.getAntecedente().nome()),
                personagem.getNivel(), AtributosDto.de(personagem.getAtributos()),
                new TreeSet<>(personagem.getPericias()), personagem.getPvAtual());
    }
}
