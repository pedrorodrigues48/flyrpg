package br.com.flyrpg.conta.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** O JSON que chega em POST /api/contas. */
public record PedidoDeCadastro(
        @NotBlank(message = "Informe o e-mail")
        @Email(message = "E-mail inválido")
        String email,

        // O BCrypt só olha os primeiros 72 bytes da senha
        @NotBlank(message = "Informe a senha")
        @Size(min = 8, max = 72, message = "A senha precisa ter de 8 a 72 caracteres")
        String senha,

        @NotBlank(message = "Informe o nome")
        @Size(max = 80, message = "O nome pode ter até 80 caracteres")
        String nome) {

    /** Tira os espaços das pontas antes de validar: e-mail colado com espaço é comum. */
    public PedidoDeCadastro {
        email = email == null ? null : email.strip();
    }
}
