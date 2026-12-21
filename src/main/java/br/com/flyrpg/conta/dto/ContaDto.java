package br.com.flyrpg.conta.dto;

import br.com.flyrpg.conta.Usuario;

/** O que a API mostra de uma conta. Nunca leva a senha nem o hash. */
public record ContaDto(Long id, String email, String nome) {

    public static ContaDto de(Usuario usuario) {
        return new ContaDto(usuario.getId(), usuario.getEmail(), usuario.getNome());
    }
}
