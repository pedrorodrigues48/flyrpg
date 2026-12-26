package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.Caracteristica.DanoExtra;
import br.com.flyrpg.regras.dnd5e.Caracteristica.Faixa;
import br.com.flyrpg.regras.dnd5e.Caracteristica.Usos;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Um talento, do SRD ou criado por alguém. Entra no lugar de um Aumento de Valor de Atributo.
 * Os efeitos ficam nos "efeitos" do conteúdo, como nos itens.
 *
 * @param minimos  atributo → o mínimo que ele pede
 * @param conjura  só para quem conjura pelo menos uma magia
 * @param ativavel gasta um uso para começar, e os efeitos só valem enquanto durar
 */
public record Talento(String codigo, String nome, String descricao, Map<Atributo, Integer> minimos, boolean conjura,
                      Usos usos, boolean ativavel, DanoExtra danoExtra) {

    /** A característica do talento não vem de nível: vale desde o 1º. */
    private static final int DESDE = 1;

    public Talento {
        descricao = descricao == null ? "" : descricao.strip();
        Map<Atributo, Integer> copia = new EnumMap<>(Atributo.class);
        if (minimos != null) {
            minimos.forEach((atributo, valor) -> {
                if (valor != null) {
                    copia.put(atributo, valor);
                }
            });
        }
        minimos = Collections.unmodifiableMap(copia);
    }

    /** Vira característica: assim os efeitos, os usos e o dano a mais seguem o mesmo caminho dos da classe. */
    public Caracteristica caracteristica(List<Efeito> efeitos) {
        return new Caracteristica(codigo, nome, DESDE, descricao, null,
                efeitos.isEmpty() ? List.of() : List.of(new Faixa(DESDE, efeitos)), null, usos, ativavel, danoExtra,
                Map.of(), List.of(), null);
    }

    /** Por que este personagem não pode pegar; vazio se pode. */
    public List<String> faltaEm(Atributos atributos, boolean conjurador) {
        List<String> falta = new ArrayList<>();
        minimos.forEach((atributo, valor) -> {
            if (atributos.valor(atributo) < valor) {
                falta.add(nome + " pede " + atributo.sigla() + " " + valor);
            }
        });
        if (conjura && !conjurador) {
            falta.add(nome + " pede saber conjurar uma magia");
        }
        return falta;
    }

    public List<String> erros() {
        List<String> erros = new ArrayList<>();
        if (descricao.length() > Caracteristica.MAXIMO_DE_LETRAS) {
            erros.add("A descrição pode ter até 10 mil letras");
        }
        if (minimos.values().stream().anyMatch(v -> v < 1 || v > AumentoDeAtributo.TETO)) {
            erros.add("O atributo mínimo vai de 1 a " + AumentoDeAtributo.TETO);
        }
        if (usos != null) {
            erros.addAll(usos.erros());
        }
        if (danoExtra != null) {
            erros.addAll(danoExtra.erros());
        }
        if (ativavel && usos == null) {
            erros.add("Para começar e encerrar, o talento precisa de usos");
        }
        return erros;
    }
}
