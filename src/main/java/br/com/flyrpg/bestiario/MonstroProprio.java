package br.com.flyrpg.bestiario;

import br.com.flyrpg.bestiario.dto.PedidoDeMonstro;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Um monstro que o mestre criou para a campanha dele. */
@Entity
@Table(name = "monstro_proprio")
public class MonstroProprio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    private String nome;
    private String tamanho;
    private String tipo;
    private String alinhamento;

    @Column(name = "classe_de_armadura")
    private int classeDeArmadura;

    private int pv;

    @Column(name = "dados_de_vida")
    private String dadosDeVida;

    private int deslocamento;
    private int forca;
    private int destreza;
    private int constituicao;
    private int inteligencia;
    private int sabedoria;
    private int carisma;
    private String nd;
    private String acoes;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected MonstroProprio() {
    }

    MonstroProprio(long campanhaId, PedidoDeMonstro pedido) {
        this.campanhaId = campanhaId;
        this.criadoEm = Instant.now();
        reescrever(pedido);
    }

    final void reescrever(PedidoDeMonstro p) {
        nome = p.nome();
        tamanho = p.tamanho();
        tipo = p.tipo();
        alinhamento = p.alinhamento();
        classeDeArmadura = p.classeDeArmadura();
        pv = p.pv();
        dadosDeVida = p.dadosDeVida();
        deslocamento = p.deslocamento();
        forca = p.forca();
        destreza = p.destreza();
        constituicao = p.constituicao();
        inteligencia = p.inteligencia();
        sabedoria = p.sabedoria();
        carisma = p.carisma();
        nd = p.nd();
        acoes = p.acoes();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getTamanho() { return tamanho; }
    public String getTipo() { return tipo; }
    public String getAlinhamento() { return alinhamento; }
    public int getClasseDeArmadura() { return classeDeArmadura; }
    public int getPv() { return pv; }
    public String getDadosDeVida() { return dadosDeVida; }
    public int getDeslocamento() { return deslocamento; }
    public int getForca() { return forca; }
    public int getDestreza() { return destreza; }
    public int getConstituicao() { return constituicao; }
    public int getInteligencia() { return inteligencia; }
    public int getSabedoria() { return sabedoria; }
    public int getCarisma() { return carisma; }
    public String getNd() { return nd; }
    public String getAcoes() { return acoes; }
}
