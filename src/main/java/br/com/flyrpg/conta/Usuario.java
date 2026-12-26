package br.com.flyrpg.conta;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Uma linha da tabela usuario. A senha nunca é guardada: só o hash dela. */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(nullable = false)
    private String nome;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    /** Sobe a cada troca de senha. Um token com o número antigo não vale mais. */
    @Column(name = "versao_do_login", nullable = false)
    private int versaoDoLogin;

    /** O JPA precisa de um construtor vazio pra montar o objeto a partir da linha. */
    protected Usuario() {
    }

    public Usuario(String email, String senhaHash, String nome) {
        this.email = email;
        this.senhaHash = senhaHash;
        this.nome = nome;
        this.criadoEm = Instant.now();
    }

    /** Os logins feitos com a senha antiga caem todos. */
    public void trocarSenha(String novoHash) {
        this.senhaHash = novoHash;
        this.versaoDoLogin++;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public int getVersaoDoLogin() {
        return versaoDoLogin;
    }

    public String getNome() {
        return nome;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
