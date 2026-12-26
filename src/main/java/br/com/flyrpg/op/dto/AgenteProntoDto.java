package br.com.flyrpg.op.dto;

import br.com.flyrpg.regras.op.Classe;

public record AgenteProntoDto(String codigo, String nome, Classe classe, String nomeDaClasse, String origem, String resumo) {
}
