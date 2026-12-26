package br.com.flyrpg.combate;

import br.com.flyrpg.regras.DuracaoDasCondicoes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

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

    /** Qual monstro é, do SRD ou de alguém; null nos personagens e nos combates de antes da V24. */
    @Column(name = "conteudo_id", updatable = false)
    private Long conteudoId;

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

    /** Quantas rodadas faltam, só para as que têm prazo. Vale para monstro e para personagem. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Integer> duracoes = Map.of();

    /** A magia em que o monstro se concentra, escrita pelo mestre. */
    private String concentracao;

    /** O mestre tirou do combate. Fica guardado para o desfazer. */
    private boolean fora;

    protected Combatente() {
    }

    static Combatente monstro(long combateId, long conteudoId, String nome, int modificador, int pv, int ca) {
        Combatente c = new Combatente();
        c.conteudoId = conteudoId;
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

    public void definirPv(int atual) {
        this.pvAtual = Math.max(0, Math.min(pvMaximo, atual));
        if (pvAtual == 0) {
            this.concentracao = null;
        }
    }

    /** De um monstro. Quem fica sem poder agir para de se concentrar. */
    void definirCondicoes(Set<String> novas, boolean naoAge) {
        this.condicoes = String.join(",", new TreeSet<>(novas));
        if (naoAge) {
            this.concentracao = null;
        }
    }

    DuracaoDasCondicoes duracoes() {
        return new DuracaoDasCondicoes(duracoes);
    }

    void definir(DuracaoDasCondicoes novas) {
        this.duracoes = novas.rodadas();
    }

    void concentrarEm(String magia) {
        this.concentracao = magia == null || magia.isBlank() ? null : magia.strip();
    }

    void sair() {
        this.fora = true;
    }

    void voltarA(RetratoDoCombate.DoCombatente retrato) {
        this.iniciativa = retrato.iniciativa();
        this.pvAtual = retrato.pvAtual();
        this.condicoes = retrato.condicoes();
        this.concentracao = retrato.concentracao();
        this.duracoes = retrato.duracoes();
        this.fora = retrato.fora();
    }

    /** As de um monstro. As do personagem estão na ficha dele. */
    public Set<String> condicoes() {
        return condicoes.isBlank() ? Set.of() : Set.of(condicoes.split(","));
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
    public Long getConteudoId() { return conteudoId; }
    public Integer getIniciativa() { return iniciativa; }
    public int getModificador() { return modificador; }
    public int getPvAtual() { return pvAtual; }
    public int getPvMaximo() { return pvMaximo; }
    public int getClasseDeArmadura() { return classeDeArmadura; }
    public String getCondicoes() { return condicoes; }
    public String getConcentracao() { return concentracao; }
    public boolean isFora() { return fora; }
}
