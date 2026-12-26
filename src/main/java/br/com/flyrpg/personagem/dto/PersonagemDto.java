package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.Raca;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * O personagem como foi escolhido (sem os números calculados: esses estão na ficha). O sistema diz às telas qual tema usar.
 *
 * @param classe         a classe com que começou
 * @param nomeDasClasses "Guerreiro" ou "Guerreiro 3 / Mago 2"
 * @param nivel          o total
 */
public record PersonagemDto(Long id, Sistema sistema, String nome, Referencia raca, Referencia classe,
                            String nomeDasClasses, List<ClasseDto> classes, Referencia antecedente,
                            int nivel, AtributosDto atributos, Set<Pericia> pericias, int pvAtual) {

    /** Uma das classes, com o nível nela. */
    public record ClasseDto(String codigo, String nome, int nivel) {
    }

    public static PersonagemDto de(PersonagemDnd5e personagem, Raca raca, Antecedente antecedente) {
        return new PersonagemDto(personagem.getId(), personagem.getSistema(), personagem.getNome(),
                new Referencia(raca.codigo(), raca.nome()),
                new Referencia(personagem.getClasse().codigo(), personagem.getClasse().nome()),
                personagem.nomeDasClasses(), personagem.getClasses().stream()
                        .map(c -> new ClasseDto(c.classe().codigo(), c.classe().nome(), c.nivel())).toList(),
                new Referencia(antecedente.codigo(), antecedente.nome()),
                personagem.getNivel(), AtributosDto.de(personagem.getAtributos()),
                new TreeSet<>(personagem.getPericias()), personagem.getPvAtual());
    }
}
