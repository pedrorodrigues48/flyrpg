package br.com.flyrpg.op.dto;

import br.com.flyrpg.regras.op.Classe;

public record AgenteNaListaDto(long id, String nome, String conceito, Classe classe, String nomeDaClasse, String origem, int nex) {
}
