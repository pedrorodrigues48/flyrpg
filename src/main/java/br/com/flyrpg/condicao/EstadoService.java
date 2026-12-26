package br.com.flyrpg.condicao;

import br.com.flyrpg.caracteristica.CaracteristicaService;
import br.com.flyrpg.condicao.dto.PedidoDeDescansoCurto;
import br.com.flyrpg.condicao.dto.DanoDto;
import br.com.flyrpg.condicao.dto.DescansoCurtoDto;
import br.com.flyrpg.condicao.dto.EstadoDto;
import br.com.flyrpg.condicao.dto.TesteContraMorteDto;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.inventario.CargasDosItens;
import br.com.flyrpg.magia.MagiaService;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Concentracao;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Descanso;
import br.com.flyrpg.regras.dnd5e.Efeito.DescansoQueDevolve;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.MagiasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PV, condições e descansos. Cada ação passa pelas regras e depois junta as
 * consequências: cair a 0 PV deixa inconsciente, o que derruba a concentração.
 */
@Service
public class EstadoService {

    private final PersonagemService personagens;
    private final MagiaService magias;
    private final RolagemService rolagens;
    private final Descanso descanso;
    private final CaracteristicaService caracteristicas;
    private final CargasDosItens cargas;

    public EstadoService(PersonagemService personagens, MagiaService magias, RolagemService rolagens,
                         Descanso descanso, CaracteristicaService caracteristicas, CargasDosItens cargas) {
        this.personagens = personagens;
        this.magias = magias;
        this.rolagens = rolagens;
        this.descanso = descanso;
        this.caracteristicas = caracteristicas;
        this.cargas = cargas;
    }

    @Transactional(readOnly = true)
    public EstadoDto ver(long personagemId, long usuarioId) {
        return mostrar(personagens.doDono(personagemId, usuarioId));
    }

    @Transactional
    public DanoDto sofrerDano(long personagemId, long usuarioId, int dano, boolean critico) {
        return sofrerDanoNaMesa(personagens.doDono(personagemId, usuarioId), dano, critico);
    }

    /** O mesmo, quando o mestre aplica no combate. Quem chama confere que o personagem está na mesa dele. */
    @Transactional
    public DanoDto sofrerDanoNaMesa(PersonagemDnd5e personagem, int dano, boolean critico) {
        PontosDeVida depois = personagem.getPontosDeVida().sofrerDano(dano, pvMaximo(personagem), critico);
        personagem.guardar(depois);
        if (depois.caido() && !depois.morto()) {
            personagem.guardar(personagem.getCondicoes().aplicar(Condicao.INCONSCIENTE));
        }
        if (depois.caido() || depois.morto()) {
            caracteristicas.encerrarTudo(personagem);
        }

        RolagemDto salvaguarda = null;
        String encerrada = null;
        Optional<MagiasDoPersonagem> doPersonagem = magias.doPersonagem(personagem);
        if (doPersonagem.isPresent() && doPersonagem.get().concentracao().isPresent()) {
            MagiasDoPersonagem antes = doPersonagem.get();
            MagiasDoPersonagem agora = depois.morto()
                    ? antes.semConcentracao()
                    : Concentracao.aposCondicoes(antes, personagem.getCondicoes());
            if (agora.concentracao().isPresent() && dano > 0) {
                // Regra: salvaguarda de CON com CD 10 ou metade do dano, o que for maior
                salvaguarda = rolarSalvaguardaDeConcentracao(personagem, dano);
                agora = Concentracao.aposDano(agora, dano, salvaguarda.total());
            }
            if (agora.concentracao().isEmpty()) {
                encerrada = antes.concentrandoEm();
            }
            magias.guardarGastos(personagem, agora);
        }
        return new DanoDto(mostrar(personagem), salvaguarda, magias.referencia(encerrada));
    }

    @Transactional
    public EstadoDto curar(long personagemId, long usuarioId, int cura) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        PontosDeVida antes = personagem.getPontosDeVida();
        PontosDeVida depois = antes.curar(cura, pvMaximo(personagem));
        personagem.guardar(depois);
        acordarSeVoltouDoZero(personagem, antes, depois);
        return mostrar(personagem);
    }

    @Transactional
    public EstadoDto perderTemporarios(long personagemId, long usuarioId, int quantidade) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        personagem.guardar(personagem.getPontosDeVida().perderTemporarios(quantidade));
        return mostrar(personagem);
    }

    @Transactional
    public EstadoDto ganharTemporarios(long personagemId, long usuarioId, int quantidade) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        personagem.guardar(personagem.getPontosDeVida().ganharTemporarios(quantidade));
        return mostrar(personagem);
    }

    /** O servidor rola o d20 e guarda no histórico de rolagens. */
    @Transactional
    public TesteContraMorteDto testeContraMorte(long personagemId, long usuarioId) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        PontosDeVida antes = personagem.getPontosDeVida();
        // Confere antes de rolar: quem não está caído não gasta rolagem
        antes.testeContraMorte(PontosDeVida.CD_CONTRA_MORTE);

        RolagemDto d20 = rolagens.rolar(usuarioId, personagemId, "Teste contra a morte", "1d20", Modo.NORMAL);
        PontosDeVida depois = antes.testeContraMorte(d20.total());
        personagem.guardar(depois);
        acordarSeVoltouDoZero(personagem, antes, depois);
        return new TesteContraMorteDto(mostrar(personagem), d20);
    }

    @Transactional
    public EstadoDto estabilizar(long personagemId, long usuarioId) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        personagem.guardar(personagem.getPontosDeVida().estabilizar());
        return mostrar(personagem);
    }

    @Transactional
    public EstadoDto aplicarCondicao(long personagemId, long usuarioId, Condicao condicao) {
        return mudarCondicoes(personagemId, usuarioId, condicoes -> condicoes.aplicar(condicao));
    }

    @Transactional
    public EstadoDto removerCondicao(long personagemId, long usuarioId, Condicao condicao) {
        return mudarCondicoes(personagemId, usuarioId, condicoes -> condicoes.remover(condicao));
    }

    @Transactional
    public EstadoDto mudarExaustao(long personagemId, long usuarioId, int nivel) {
        return mudarCondicoes(personagemId, usuarioId, condicoes -> condicoes.comExaustao(nivel));
    }

    @Transactional
    public DescansoCurtoDto descansoCurto(long personagemId, long usuarioId, PedidoDeDescansoCurto pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Ficha ficha = personagens.calcularFicha(personagem);
        int constituicao = ficha.modificador(Atributo.CONSTITUICAO);
        Descanso.ResultadoDoCurto resultado = pedido.porTamanho() == null
                ? descanso.curto(estadoDasRegras(personagem), ficha.pvMaximo(), constituicao, pedido.dados())
                : descanso.curto(estadoDasRegras(personagem), ficha.pvMaximo(), constituicao, pedido.porTamanho());
        guardar(personagem, resultado.estado());
        caracteristicas.descansar(personagem, DescansoQueDevolve.CURTO);
        return new DescansoCurtoDto(mostrar(personagem), resultado.rolagens(), resultado.pvRecuperados());
    }

    @Transactional
    public EstadoDto descansoLongo(long personagemId, long usuarioId) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Ficha ficha = personagens.calcularFicha(personagem);
        guardar(personagem, descanso.longo(estadoDasRegras(personagem), ficha.pvMaximo()));
        caracteristicas.descansar(personagem, DescansoQueDevolve.LONGO);
        cargas.amanhecer(personagem); // Regra: os itens recarregam ao amanhecer
        return mostrar(personagem);
    }

    private EstadoDto mudarCondicoes(long personagemId, long usuarioId, UnaryOperator<Condicoes> mudanca) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        mudarCondicoesNaMesa(personagem, mudanca);
        return mostrar(personagem);
    }

    /**
     * O mesmo, quando o mestre muda no combate. Quem chama confere que o personagem está na mesa dele.
     *
     * @return o nome da magia que ele parou de manter, ou null
     */
    @Transactional
    public String mudarCondicoesNaMesa(PersonagemDnd5e personagem, UnaryOperator<Condicoes> mudanca) {
        String mantinha = personagem.getConcentrandoEm();
        Condicoes condicoes = mudanca.apply(personagem.getCondicoes());
        personagem.guardar(condicoes);

        PontosDeVida pv = personagem.getPontosDeVida();
        if (condicoes.morto()) {
            // Exaustão 6: morte
            pv = new PontosDeVida(0, 0, 0, 0, true);
        } else if (pv.atual() > pvMaximo(personagem)) {
            // Exaustão 4 corta o PV máximo pela metade: o atual não pode passar dele
            pv = new PontosDeVida(pvMaximo(personagem), pv.temporarios(), pv.sucessos(), pv.falhas(), pv.morto());
        }
        personagem.guardar(pv);

        if (condicoes.morto() || condicoes.tem(Condicao.INCONSCIENTE)) {
            caracteristicas.encerrarTudo(personagem);
        }
        // Incapacitado (ou morto) não mantém concentração
        magias.doPersonagem(personagem).ifPresent(atuais -> magias.guardarGastos(personagem,
                condicoes.morto() ? atuais.semConcentracao() : Concentracao.aposCondicoes(atuais, condicoes)));
        return mantinha == null || personagem.getConcentrandoEm() != null ? null : magias.referencia(mantinha).nome();
    }

    /** O nome da magia que o personagem mantém agora, ou null. */
    @Transactional(readOnly = true)
    public String concentracaoDe(PersonagemDnd5e personagem) {
        var magia = magias.referencia(personagem.getConcentrandoEm());
        return magia == null ? null : magia.nome();
    }

    @Transactional(readOnly = true)
    public RetratoDoEstado retratar(PersonagemDnd5e personagem) {
        Condicoes condicoes = personagem.getCondicoes();
        return new RetratoDoEstado(personagem.getPontosDeVida(), condicoes.marcadas(), condicoes.exaustao(),
                personagem.getConcentrandoEm(), caracteristicas.ativas(personagem));
    }

    /**
     * Desfaz uma mudança do combate.
     *
     * @param deveEstar como o personagem ficou depois dela
     * @return false, sem mexer em nada, se ele já não está assim: o jogador mudou a ficha depois
     */
    @Transactional
    public boolean voltarA(PersonagemDnd5e personagem, RetratoDoEstado deveEstar, RetratoDoEstado antes) {
        if (!retratar(personagem).equals(deveEstar)) {
            return false;
        }
        personagem.guardar(antes.pv());
        personagem.guardar(new Condicoes(antes.condicoes(), antes.exaustao()));
        personagem.concentrarEm(antes.concentrandoEm());
        caracteristicas.voltarAtivas(personagem, antes.ativas());
        return true;
    }

    private void acordarSeVoltouDoZero(PersonagemDnd5e personagem, PontosDeVida antes, PontosDeVida depois) {
        if (antes.atual() == 0 && depois.atual() > 0) {
            personagem.guardar(personagem.getCondicoes().remover(Condicao.INCONSCIENTE));
        }
    }

    private RolagemDto rolarSalvaguardaDeConcentracao(PersonagemDnd5e personagem, int dano) {
        Ficha ficha = personagens.calcularFicha(personagem);
        int bonus = ficha.salvaguarda(Atributo.CONSTITUICAO);
        String expressao = bonus == 0 ? "1d20" : "1d20" + (bonus > 0 ? "+" : "") + bonus;
        Modo modo = personagem.getCondicoes().modoDeSalvaguarda(Atributo.CONSTITUICAO);
        String descricao = "Salvaguarda de concentração (CD " + Concentracao.cdAoSofrer(dano) + ")";
        return rolagens.rolar(personagem.getDonoId(), personagem.getId(), descricao, expressao, modo);
    }

    private Descanso.Estado estadoDasRegras(PersonagemDnd5e personagem) {
        return new Descanso.Estado(personagem.getPontosDeVida(), personagem.getDadosDeVida(),
                personagem.getCondicoes(), magias.doPersonagem(personagem).orElse(null));
    }

    private void guardar(PersonagemDnd5e personagem, Descanso.Estado estado) {
        personagem.guardar(estado.pv());
        personagem.guardar(estado.dadosDeVida());
        personagem.guardar(estado.condicoes());
        if (estado.magias() != null) {
            magias.guardarGastos(personagem, estado.magias());
        }
    }

    /** O PV máximo de agora: o da ficha, cortado pela exaustão. */
    private int pvMaximo(PersonagemDnd5e personagem) {
        return personagem.getCondicoes().pvMaximoCom(personagens.calcularFicha(personagem).pvMaximo());
    }

    /** Regra: ou tem, ou não tem; não acumula. */
    @Transactional
    public EstadoDto mudarInspiracao(long personagemId, long usuarioId, boolean tem) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        personagem.setInspiracao(tem);
        return mostrar(personagem);
    }

    private EstadoDto mostrar(PersonagemDnd5e personagem) {
        Ficha ficha = personagens.calcularFicha(personagem);
        Condicoes condicoes = personagem.getCondicoes();
        PontosDeVida pv = personagem.getPontosDeVida();
        var dadosDeVida = personagem.getDadosDeVida();

        List<EstadoDto.CondicaoDto> marcadas = Arrays.stream(Condicao.values())
                .filter(condicoes.marcadas()::contains)
                .map(condicao -> new EstadoDto.CondicaoDto(condicao, condicao.nome()))
                .toList();
        return new EstadoDto(
                new EstadoDto.Pv(pv.atual(), condicoes.pvMaximoCom(ficha.pvMaximo()), pv.temporarios(),
                        pv.caido(), pv.estavel(), pv.morto(), pv.sucessos(), pv.falhas()),
                dadosDeVida.porTamanho().stream()
                        .map(d -> new EstadoDto.DadosDeVida(d.faces(), d.total(), d.disponiveis())).toList(),
                marcadas, condicoes.exaustao(), condicoes.incapacitado(),
                condicoes.deslocamentoCom(ficha.deslocamento()),
                new EstadoDto.Modos(condicoes.modoDeAtaque(), condicoes.modoDeTeste(),
                        condicoes.modoDosAtaquesContra(true), condicoes.modoDosAtaquesContra(false),
                        condicoes.acertoDePertoViraCritico()), personagem.isInspiracao());
    }
}
