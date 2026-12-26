package br.com.flyrpg.regras.op;

import java.util.List;

/** O caminho dentro da classe, com uma habilidade nos NEX 10%, 40%, 65% e 99%. */
public record Trilha(String codigo, String nome, Classe classe, String descricao, List<HabilidadeDeTrilha> habilidades) {

    public record HabilidadeDeTrilha(int nex, String nome, String custo, String descricao, List<Efeito> efeitos) {

        public HabilidadeDeTrilha {
            efeitos = efeitos == null ? List.of() : List.copyOf(efeitos);
        }
    }

    public Trilha {
        habilidades = habilidades == null ? List.of() : List.copyOf(habilidades);
    }

    public List<HabilidadeDeTrilha> ate(int passo) {
        return habilidades.stream().filter(h -> h.nex() <= Nex.porcento(passo)).toList();
    }
}
