package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.DadosDaFicha;
import br.com.flyrpg.regras.dnd5e.DadosDeVida;
import br.com.flyrpg.regras.dnd5e.Equipamento;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.PersonagemCriado;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.ResultadoDaSubida;
import br.com.flyrpg.regras.dnd5e.srd.Antecedentes;
import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * A linha da tabela personagem. Guarda as escolhas e o estado do jogo;
 * pra calcular a ficha, vira DadosDaFicha e passa pelas regras.
 */
@Entity
@Table(name = "personagem")
public class Personagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dono_id", nullable = false, updatable = false)
    private long donoId;

    @Column(nullable = false, updatable = false)
    @Enumerated(EnumType.STRING)
    private Sistema sistema = Sistema.DND_5E;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, updatable = false)
    private String raca;

    @Column(nullable = false, updatable = false)
    private String classe;

    @Column(nullable = false, updatable = false)
    private String antecedente;

    private int nivel;

    private int forca;
    private int destreza;
    private int constituicao;
    private int inteligencia;
    private int sabedoria;
    private int carisma;

    @Column(name = "pv_base")
    private int pvBase;

    @Column(name = "pv_atual")
    private int pvAtual;

    private int pc;
    private int pp;
    private int pe;
    private int po;
    private int pl;

    @Column(name = "concentrando_em")
    private String concentrandoEm;

    /** O código da subclasse, do SRD ou criada por alguém; null enquanto não escolheu. */
    private String subclasse;

    /** Falso só em quem é de antes das características: os números não mudam até a pessoa aceitar. */
    @Column(name = "caracteristicas_na_conta")
    private boolean caracteristicasNaConta = true;

    @ElementCollection
    @CollectionTable(name = "pericia_do_personagem", joinColumns = @JoinColumn(name = "personagem_id"))
    @Column(name = "pericia")
    @Enumerated(EnumType.STRING)
    private Set<Pericia> pericias = new HashSet<>();

    @Column(name = "pv_temporario")
    private int pvTemporario;

    @Column(name = "sucessos_contra_morte")
    private int sucessosContraMorte;

    @Column(name = "falhas_contra_morte")
    private int falhasContraMorte;

    private boolean morto;

    @Column(name = "dados_de_vida_gastos")
    private int dadosDeVidaGastos;

    private int exaustao;

    @ElementCollection
    @CollectionTable(name = "condicao_ativa", joinColumns = @JoinColumn(name = "personagem_id"))
    @Column(name = "condicao")
    @Enumerated(EnumType.STRING)
    private Set<Condicao> condicoes = new HashSet<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Personagem() {
    }

    /** Guarda o que o CriadorDePersonagem aprovou, começando com o PV cheio. */
    public Personagem(long donoId, PersonagemCriado criado, int pvMaximo) {
        this.donoId = donoId;
        this.nome = criado.nome();
        this.raca = criado.raca().codigo();
        this.classe = criado.classe().codigo();
        this.antecedente = criado.antecedente().codigo();
        this.nivel = criado.nivel();
        setAtributos(criado.atributos());
        this.pvBase = criado.pvBase();
        this.pvAtual = pvMaximo;
        this.pericias = EnumSet.copyOf(criado.pericias());
        this.criadoEm = Instant.now();
    }

    /** O que as regras precisam pra calcular a ficha, com o que ele está usando e o que ganhou das classes. */
    DadosDaFicha dadosDaFicha(Equipamento.Vestido vestido, CaracteristicasDoPersonagem caracteristicas) {
        Classe daClasse = getClasse();
        return new DadosDaFicha(getRaca(), daClasse, nivel, getAtributos(), pericias, Set.of(),
                daClasse.salvaguardas(), pvBase, null, false).vestindo(vestido).com(caracteristicas);
    }

    public Bolsa getBolsa() {
        return new Bolsa(pc, pp, pe, po, pl);
    }

    /** Quem decide se a troca vale (troco, moedas que faltam) é a Bolsa, nas regras. */
    public void guardarNaBolsa(Bolsa bolsa) {
        this.pc = bolsa.pc();
        this.pp = bolsa.pp();
        this.pe = bolsa.pe();
        this.po = bolsa.po();
        this.pl = bolsa.pl();
    }

    public PontosDeVida getPontosDeVida() {
        return new PontosDeVida(pvAtual, pvTemporario, sucessosContraMorte, falhasContraMorte, morto);
    }

    public void guardar(PontosDeVida pv) {
        this.pvAtual = pv.atual();
        this.pvTemporario = pv.temporarios();
        this.sucessosContraMorte = pv.sucessos();
        this.falhasContraMorte = pv.falhas();
        this.morto = pv.morto();
    }

    /** Um dado de vida por nível, do tamanho do dado da classe. */
    public DadosDeVida getDadosDeVida() {
        return new DadosDeVida(getClasse().dadoDeVida(), nivel, dadosDeVidaGastos);
    }

    public void guardar(DadosDeVida dados) {
        this.dadosDeVidaGastos = dados.gastos();
    }

    public Condicoes getCondicoes() {
        return new Condicoes(condicoes, exaustao);
    }

    public void guardar(Condicoes novas) {
        this.condicoes.clear();
        this.condicoes.addAll(novas.marcadas());
        this.exaustao = novas.exaustao();
    }

    public String getConcentrandoEm() {
        return concentrandoEm;
    }

    /** Código da magia mantida, ou null. Quem decide quando a concentração cai são as regras. */
    public void concentrarEm(String codigoDaMagia) {
        this.concentrandoEm = codigoDaMagia;
    }

    /** Tirar o amuleto que aumentava o PV máximo não deixa o PV atual acima dele. */
    public void limitarPv(int pvMaximo) {
        this.pvAtual = Math.min(pvAtual, pvMaximo);
    }

    /** Ganhar PV máximo dá os PV na hora, a não ser para quem está caído; perder só corta o que sobra. */
    void ajustarPv(int maximoAntes, int maximoAgora) {
        int ganho = Math.max(0, maximoAgora - maximoAntes);
        this.pvAtual = Math.min(maximoAgora, pvAtual == 0 ? 0 : pvAtual + ganho);
    }

    public String getSubclasse() {
        return subclasse;
    }

    public void escolherSubclasse(String codigo) {
        this.subclasse = codigo;
    }

    public boolean isCaracteristicasNaConta() {
        return caracteristicasNaConta;
    }

    public void porCaracteristicasNaConta() {
        this.caracteristicasNaConta = true;
    }

    /** Guarda o novo nível; os PV ganhos entram em {@link #ganharPvDoNivel(int)}. */
    void aplicar(ResultadoDaSubida subida) {
        this.nivel = subida.nivel();
        setAtributos(subida.dados().atributos());
        this.pvBase = subida.dados().pvBase();
    }

    void ganharPvDoNivel(int ganhos) {
        this.pvAtual += ganhos;
    }

    public boolean ehDe(long usuarioId) {
        return donoId == usuarioId;
    }

    public Raca getRaca() {
        return Racas.porCodigo(raca).orElseThrow();
    }

    public Classe getClasse() {
        return Classes.porCodigo(classe).orElseThrow();
    }

    public Antecedente getAntecedente() {
        return Antecedentes.porCodigo(antecedente).orElseThrow();
    }

    public Atributos getAtributos() {
        return new Atributos(forca, destreza, constituicao, inteligencia, sabedoria, carisma);
    }

    void setAtributos(Atributos atributos) {
        this.forca = atributos.forca();
        this.destreza = atributos.destreza();
        this.constituicao = atributos.constituicao();
        this.inteligencia = atributos.inteligencia();
        this.sabedoria = atributos.sabedoria();
        this.carisma = atributos.carisma();
    }

    public Long getId() {
        return id;
    }

    public long getDonoId() {
        return donoId;
    }

    public Sistema getSistema() {
        return sistema;
    }

    public String getNome() {
        return nome;
    }

    public int getNivel() {
        return nivel;
    }

    public int getPvBase() {
        return pvBase;
    }

    public int getPvAtual() {
        return pvAtual;
    }

    public Set<Pericia> getPericias() {
        return Set.copyOf(pericias);
    }
}
