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
import br.com.flyrpg.regras.dnd5e.NivelDeClasse;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.PersonagemCriado;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.ReservaDeDados;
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
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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

    /** O total, somando todas as classes. */
    private int nivel;

    @ElementCollection
    @CollectionTable(name = "classe_do_personagem", joinColumns = @JoinColumn(name = "personagem_id"))
    @OrderColumn(name = "posicao")
    private List<OutraClasse> outrasClasses = new ArrayList<>();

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

    /** O código da subclasse da primeira classe, do SRD ou criada por alguém; null enquanto não escolheu. */
    private String subclasse;

    /** Falso só em quem é de antes das características: os números não mudam até a pessoa aceitar. */
    @Column(name = "caracteristicas_na_conta")
    private boolean caracteristicasNaConta = true;

    @ElementCollection
    @CollectionTable(name = "pericia_do_personagem", joinColumns = @JoinColumn(name = "personagem_id"))
    @Column(name = "pericia")
    @Enumerated(EnumType.STRING)
    private Set<Pericia> pericias = new HashSet<>();

    /** Os códigos dos talentos, do SRD ou criados por alguém. */
    @ElementCollection
    @CollectionTable(name = "talento_do_personagem", joinColumns = @JoinColumn(name = "personagem_id"))
    @Column(name = "talento")
    private Set<String> talentos = new HashSet<>();

    /** O que escolheu ou aprendeu, fora o que a raça e a classe já dão. */
    @ElementCollection
    @CollectionTable(name = "idioma_do_personagem", joinColumns = @JoinColumn(name = "personagem_id"))
    @Column(name = "idioma")
    private Set<String> idiomas = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "ferramenta_do_personagem", joinColumns = @JoinColumn(name = "personagem_id"))
    @Column(name = "ferramenta")
    private Set<String> ferramentas = new HashSet<>();

    private boolean inspiracao;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Avanco avanco = Avanco.MARCOS;

    private int xp;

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
        // Regra: só a primeira classe dá proficiência em salvaguardas
        return new DadosDaFicha(getRaca(), getClasses(), getAtributos(), pericias, Set.of(),
                getClasse().salvaguardas(), pvBase, null, false, List.of()).vestindo(vestido).com(caracteristicas);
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

    /** Um dado de vida por nível, do tamanho do dado de cada classe. */
    public ReservaDeDados getDadosDeVida() {
        List<DadosDeVida> dados = new ArrayList<>();
        dados.add(new DadosDeVida(getClasse().dadoDeVida(), nivelNaPrimeira(), dadosDeVidaGastos));
        outrasClasses.forEach(c -> dados.add(new DadosDeVida(classe(c.getClasse()).dadoDeVida(), c.getNivel(),
                c.getDadosDeVidaGastos())));
        return new ReservaDeDados(dados);
    }

    public void guardar(ReservaDeDados dados) {
        this.dadosDeVidaGastos = dados.porClasse().getFirst().gastos();
        for (int i = 0; i < outrasClasses.size(); i++) {
            outrasClasses.get(i).setDadosDeVidaGastos(dados.porClasse().get(i + 1).gastos());
        }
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

    /** Todas as classes com os níveis; a primeira é a de quando foi criado. */
    public List<NivelDeClasse> getClasses() {
        List<NivelDeClasse> classes = new ArrayList<>();
        classes.add(new NivelDeClasse(getClasse(), nivelNaPrimeira()));
        outrasClasses.forEach(c -> classes.add(new NivelDeClasse(classe(c.getClasse()), c.getNivel())));
        return List.copyOf(classes);
    }

    private int nivelNaPrimeira() {
        return nivel - outrasClasses.stream().mapToInt(OutraClasse::getNivel).sum();
    }

    /** O nível nesta classe; 0 se não tem. */
    public int nivelEm(String codigoDaClasse) {
        return getClasses().stream().filter(c -> c.ehDe(codigoDaClasse)).mapToInt(NivelDeClasse::nivel).sum();
    }

    /** "Guerreiro" ou "Guerreiro 3 / Mago 2". */
    public String nomeDasClasses() {
        return outrasClasses.isEmpty() ? getClasse().nome() : getClasses().stream()
                .map(c -> c.classe().nome() + " " + c.nivel()).collect(Collectors.joining(" / "));
    }

    /** O código da subclasse desta classe, ou null se ainda não escolheu. */
    public String getSubclasse(String codigoDaClasse) {
        return classe.equals(codigoDaClasse) ? subclasse : outrasClasses.stream()
                .filter(c -> c.getClasse().equals(codigoDaClasse)).map(OutraClasse::getSubclasse)
                .filter(Objects::nonNull).findFirst().orElse(null);
    }

    public void escolherSubclasse(String codigoDaClasse, String codigo) {
        if (classe.equals(codigoDaClasse)) {
            this.subclasse = codigo;
        } else {
            outrasClasses.stream().filter(c -> c.getClasse().equals(codigoDaClasse)).forEach(c -> c.setSubclasse(codigo));
        }
    }

    public Set<String> getTalentos() {
        return Set.copyOf(talentos);
    }

    public Set<String> getIdiomas() {
        return Set.copyOf(idiomas);
    }

    public Set<String> getFerramentas() {
        return Set.copyOf(ferramentas);
    }

    public void aprender(Set<String> novosIdiomas, Set<String> novasFerramentas) {
        trocar(idiomas, novosIdiomas);
        trocar(ferramentas, novasFerramentas);
    }

    private static <T> void trocar(Set<T> guardados, Set<T> novos) {
        guardados.retainAll(novos);
        guardados.addAll(novos);
    }

    public boolean isInspiracao() {
        return inspiracao;
    }

    public void setInspiracao(boolean inspiracao) {
        this.inspiracao = inspiracao;
    }

    public Avanco getAvanco() {
        return avanco;
    }

    public void setAvanco(Avanco avanco) {
        this.avanco = avanco;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public boolean isCaracteristicasNaConta() {
        return caracteristicasNaConta;
    }

    public void porCaracteristicasNaConta() {
        this.caracteristicasNaConta = true;
    }

    /** Guarda o novo nível; os PV ganhos entram em {@link #ganharPvDoNivel(int)}. */
    public void aplicar(ResultadoDaSubida subida, String talento) {
        guardar(subida.dados().classes(), subida.dados().atributos(), subida.dados().pericias(), subida.dados().pvBase());
        if (talento != null) {
            talentos.add(talento);
        }
    }

    /** Volta às escolhas de antes do último nível. */
    public void voltarA(List<NivelDeClasse> classes, Map<String, String> subclasses, Atributos atributos,
                        Set<Pericia> pericias, Set<String> talentos, int pvBase) {
        guardar(classes, atributos, pericias, pvBase);
        classes.forEach(c -> escolherSubclasse(c.classe().codigo(), subclasses.get(c.classe().codigo())));
        trocar(this.talentos, talentos);
    }

    private void guardar(List<NivelDeClasse> classes, Atributos atributos, Set<Pericia> pericias, int pvBase) {
        this.nivel = classes.stream().mapToInt(NivelDeClasse::nivel).sum();
        outrasClasses.removeIf(c -> classes.stream().noneMatch(n -> n.ehDe(c.getClasse())));
        for (NivelDeClasse nova : classes.subList(1, classes.size())) {
            outrasClasses.stream().filter(c -> nova.ehDe(c.getClasse())).findFirst().ifPresentOrElse(
                    c -> c.setNivel(nova.nivel()),
                    () -> outrasClasses.add(new OutraClasse(nova.classe().codigo(), nova.nivel())));
        }
        this.dadosDeVidaGastos = Math.min(dadosDeVidaGastos, nivelNaPrimeira());
        setAtributos(atributos);
        trocar(this.pericias, pericias);
        this.pvBase = pvBase;
    }

    public void ganharPvDoNivel(int ganhos) {
        this.pvAtual += ganhos;
    }

    /** Tira os PV que o nível deu, sem derrubar quem estava de pé. */
    public void perderPvDoNivel(int perdidos) {
        this.pvAtual = pvAtual == 0 ? 0 : Math.max(1, pvAtual - Math.max(0, perdidos));
    }

    public boolean ehDe(long usuarioId) {
        return donoId == usuarioId;
    }

    public Raca getRaca() {
        return Racas.porCodigo(raca).orElseThrow();
    }

    public Classe getClasse() {
        return classe(classe);
    }

    private static Classe classe(String codigo) {
        return Classes.porCodigo(codigo).orElseThrow();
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
