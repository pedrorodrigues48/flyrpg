package br.com.flyrpg.combate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Alguém no combate: um monstro ou um personagem do grupo. */
@Entity
@Table(name = "combatente")
public class Combatente {

    public enum Tipo {
        MONSTRO,
        PERSONAGEM
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "combate_id", nullable = false, updatable = false)
    private long combateId;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Tipo tipo;

    @Column(name = "personagem_id")
    private Long personagemId;

    private Integer iniciativa;

    @Column(nullable = false)
    private int modificador;

    @Column(name = "pv_atual", nullable = false)
    private int pvAtual;

    @Column(name = "pv_maximo", nullable = false)
    private int pvMaximo;

    @Column(name = "classe_de_armadura", nullable = false)
    private int classeDeArmadura;

    @Column(nullable = false)
    private String condicoes = "";

    protected Combatente() {
    }

    static Combatente monstro(long combateId, String nome, int modificador, int pv, int ca) {
        Combatente c = new Combatente();
        c.combateId = combateId;
        c.tipo = Tipo.MONSTRO;
        c.nome = nome;
        c.modificador = modificador;
        c.pvAtual = pv;
        c.pvMaximo = pv;
        c.classeDeArmadura = ca;
        return c;
    }

    static Combatente personagem(long combateId, long personagemId, String nome, int modificador) {
        Combatente c = new Combatente();
        c.combateId = combateId;
        c.tipo = Tipo.PERSONAGEM;
        c.personagemId = personagemId;
        c.nome = nome;
        c.modificador = modificador;
        return c;
    }

    void definirIniciativa(Integer valor) {
        this.iniciativa = valor;
    }

    void definirPv(int atual) {
        this.pvAtual = Math.max(0, Math.min(pvMaximo, atual));
    }

    void definirCondicoes(String codigos) {
        this.condicoes = codigos;
    }

    public boolean ehMonstro() {
        return tipo == Tipo.MONSTRO;
    }

    /** Monstro a 0 PV está fora do combate; personagem fica até o mestre tirar. */
    public boolean ativo() {
        return !ehMonstro() || pvAtual > 0;
    }

    public Long getId() { return id; }
    public long getCombateId() { return combateId; }
    public String getNome() { return nome; }
    public Tipo getTipo() { return tipo; }
    public Long getPersonagemId() { return personagemId; }
    public Integer getIniciativa() { return iniciativa; }
    public int getModificador() { return modificador; }
    public int getPvAtual() { return pvAtual; }
    public int getPvMaximo() { return pvMaximo; }
    public int getClasseDeArmadura() { return classeDeArmadura; }
    public String getCondicoes() { return condicoes; }
}
