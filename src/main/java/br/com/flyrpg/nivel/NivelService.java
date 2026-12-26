package br.com.flyrpg.nivel;

import br.com.flyrpg.caracteristica.CaracteristicasGuardadas;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.magia.MagiaService;
import br.com.flyrpg.nivel.dto.NivelDto;
import br.com.flyrpg.nivel.dto.PedidoDeSubidaDeNivel;
import br.com.flyrpg.nivel.dto.SubidaDeNivelDto;
import br.com.flyrpg.personagem.Avanco;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.Referencia;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Estado;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.DadosDaFicha;
import br.com.flyrpg.regras.dnd5e.Experiencia;
import br.com.flyrpg.regras.dnd5e.Multiclasse;
import br.com.flyrpg.regras.dnd5e.NivelDeClasse;
import br.com.flyrpg.regras.dnd5e.PedidoDeSubida;
import br.com.flyrpg.regras.dnd5e.ProgressaoDeClasse;
import br.com.flyrpg.regras.dnd5e.ResultadoDaSubida;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import br.com.flyrpg.regras.dnd5e.SubidaDeNivel;
import br.com.flyrpg.regras.dnd5e.Talento;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Multiclasses;
import br.com.flyrpg.regras.dnd5e.srd.Progressoes;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Subir de nível, desfazer o último, e o avanço por marcos ou por XP. */
@Service
public class NivelService {

    private final PersonagemService personagens;
    private final SubidaDeNivel subidaDeNivel;
    private final CaracteristicasGuardadas caracteristicas;
    private final MagiaService magias;
    private final ConteudoService conteudos;
    private final NivelDesfazivelRepository desfaziveis;

    public NivelService(PersonagemService personagens, SubidaDeNivel subidaDeNivel,
                        CaracteristicasGuardadas caracteristicas, MagiaService magias, ConteudoService conteudos,
                        NivelDesfazivelRepository desfaziveis) {
        this.personagens = personagens;
        this.subidaDeNivel = subidaDeNivel;
        this.caracteristicas = caracteristicas;
        this.magias = magias;
        this.conteudos = conteudos;
        this.desfaziveis = desfaziveis;
    }

    @Transactional(readOnly = true)
    public NivelDto ver(long personagemId, long usuarioId) {
        return mostrar(personagens.doDono(personagemId, usuarioId));
    }

    @Transactional
    public NivelDto mudarAvanco(long personagemId, long usuarioId, Avanco avanco) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        personagem.setAvanco(avanco);
        if (avanco == Avanco.XP) {
            // Quem já está no nível 5 começa com o XP do nível 5, e não com zero
            personagem.setXp(Math.max(personagem.getXp(), Experiencia.xpParaONivel(personagem.getNivel())));
        }
        return mostrar(personagem);
    }

    @Transactional
    public NivelDto ganharXp(long personagemId, long usuarioId, int quantidade) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        if (personagem.getAvanco() != Avanco.XP) {
            throw new RegraVioladaException(List.of("Este personagem avança por marcos. Troque para XP antes"));
        }
        personagem.setXp(Math.clamp((long) personagem.getXp() + quantidade, 0, 1_000_000));
        return mostrar(personagem);
    }

    /**
     * O XP que o mestre dá. Quem chama confere que o personagem está na mesa dele.
     *
     * @return falso se ele avança por marcos: aí o XP não serve para nada
     */
    @Transactional
    public boolean receberXp(PersonagemDnd5e personagem, int quantidade) {
        if (personagem.getAvanco() != Avanco.XP) {
            return false;
        }
        personagem.setXp(Math.clamp((long) personagem.getXp() + quantidade, 0, 1_000_000));
        return true;
    }

    /** As regras decidem o que muda; aqui só se guarda o resultado e o retrato de antes, para poder desfazer. */
    @Transactional
    public SubidaDeNivelDto subir(long personagemId, long usuarioId, PedidoDeSubidaDeNivel pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        PedidoDeSubida paraRegras = paraRegras(pedido, personagem, usuarioId);
        if (faltaXp(personagem)) {
            throw new RegraVioladaException(List.of("O nível " + (personagem.getNivel() + 1) + " pede "
                    + Experiencia.xpParaONivel(personagem.getNivel() + 1) + " XP, e você tem " + personagem.getXp()));
        }
        if (caracteristicas.de(personagem).foraDaConta().isEmpty()) {
            // Nada mudaria hoje: o que chegar daqui em diante já entra sozinho
            personagem.porCaracteristicasNaConta();
        }
        NivelDesfazivel.Retrato retrato = retratoDe(personagem);
        int antes = personagens.calcularFicha(personagem).pvMaximo();
        ResultadoDaSubida subida = subidaDeNivel.subir(personagens.dadosDaFicha(personagem), paraRegras);
        personagem.aplicar(subida, pedido.talento());

        Classe classe = paraRegras.classe() == null ? personagem.getClasse() : paraRegras.classe();
        subida = subida.comPv(antes, personagens.calcularFicha(personagem).pvMaximo(),
                ganhos(personagem, classe, personagem.nivelEm(classe.codigo())));
        personagem.ganharPvDoNivel(subida.pvGanhos());
        desfaziveis.save(new NivelDesfazivel(chave(personagem), retrato));
        return SubidaDeNivelDto.de(personagens.mostrar(personagem), subida);
    }

    /** Volta às escolhas de antes do último nível e tira os PV que ele deu. */
    @Transactional
    public NivelDto desfazer(long personagemId, long usuarioId) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        NivelDesfazivel ultimo = desfaziveis.findById(chave(personagem))
                .orElseThrow(() -> new RegraVioladaException(List.of(personagem.getNivel() == 1
                        ? "Já está no nível 1"
                        : "Este nível é de antes do FlyRPG guardar como o personagem estava: não dá para desfazer")));
        NivelDesfazivel.Retrato antes = ultimo.getAntes();
        int pvAgora = personagens.calcularFicha(personagem).pvMaximo();

        Estado estado = caracteristicas.de(personagem).estado();
        Map<String, String> subclasses = new HashMap<>();
        antes.classes().forEach(c -> subclasses.put(c.classe(), c.subclasse()));
        personagem.voltarA(antes.classes().stream().map(c -> new NivelDeClasse(classe(c.classe()), c.nivel())).toList(),
                subclasses, atributos(antes.atributos()), antes.pericias(), antes.talentos(), antes.pvBase());
        caracteristicas.guardar(personagem, comEscolhas(personagem, antes.escolhas(), estado));
        magias.voltarA(personagem, antes.magias());

        personagem.perderPvDoNivel(pvAgora - personagens.calcularFicha(personagem).pvMaximo());
        desfaziveis.delete(ultimo);
        desfaziveis.flush();
        return mostrar(personagem);
    }

    /** O que gastou continua gasto; o que era só do nível desfeito some. */
    private CaracteristicasDoPersonagem comEscolhas(PersonagemDnd5e personagem, Map<String, List<String>> escolhas, Estado estado) {
        CaracteristicasDoPersonagem atuais = caracteristicas.de(personagem);
        List<String> chaves = atuais.contadores(personagens.calcularFicha(personagem).valores()).stream().map(CaracteristicasDoPersonagem.Contador::chave).toList();
        Map<String, Integer> gastos = new HashMap<>(estado.gastos());
        gastos.keySet().retainAll(chaves);
        return atuais.com(new Estado(escolhas, gastos,
                estado.ativas().stream().filter(chaves::contains).collect(Collectors.toSet())));
    }

    private NivelDesfazivel.Retrato retratoDe(PersonagemDnd5e p) {
        return new NivelDesfazivel.Retrato(
                p.getClasses().stream().map(c -> new NivelDesfazivel.ClasseGuardada(c.classe().codigo(), c.nivel(),
                        p.getSubclasse(c.classe().codigo()))).toList(),
                Arrays.stream(Atributo.values()).collect(Collectors.toMap(Function.identity(), p.getAtributos()::valor)),
                p.getPericias(), p.getTalentos(), p.getPvBase(), caracteristicas.de(p).estado().escolhas(),
                magias.aprendidas(p));
    }

    private static Atributos atributos(Map<Atributo, Integer> valores) {
        return new Atributos(valores.get(Atributo.FORCA), valores.get(Atributo.DESTREZA),
                valores.get(Atributo.CONSTITUICAO), valores.get(Atributo.INTELIGENCIA),
                valores.get(Atributo.SABEDORIA), valores.get(Atributo.CARISMA));
    }

    private PedidoDeSubida paraRegras(PedidoDeSubidaDeNivel pedido, PersonagemDnd5e personagem, long usuarioId) {
        Classe classe = pedido.classe() == null ? null : classe(pedido.classe());
        return new PedidoDeSubida(pedido.metodoDePv(), pedido.aumentoDasRegras(),
                talento(pedido.talento(), personagem, usuarioId), classe, pedido.pericias());
    }

    private Talento talento(String codigo, PersonagemDnd5e personagem, long usuarioId) {
        if (codigo == null) {
            return null;
        }
        Conteudo conteudo = conteudos.visivel(TipoDeConteudo.TALENTO, codigo, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Talento não encontrado"));
        if (personagem.getTalentos().contains(codigo)) {
            throw new RegraVioladaException(List.of("Você já tem o talento " + conteudo.getNome()));
        }
        return conteudos.paraRegra(conteudo, Talento.class);
    }

    private static Classe classe(String codigo) {
        return Classes.porCodigo(codigo)
                .orElseThrow(() -> new RegraVioladaException(List.of("Classe não existe: " + codigo)));
    }

    private static NivelDesfazivel.Chave chave(PersonagemDnd5e personagem) {
        return new NivelDesfazivel.Chave(personagem.getId(), personagem.getNivel());
    }

    private static boolean faltaXp(PersonagemDnd5e p) {
        return p.getAvanco() == Avanco.XP && p.getNivel() < Experiencia.NIVEL_MAXIMO
                && p.getXp() < Experiencia.xpParaONivel(p.getNivel() + 1);
    }

    private List<String> ganhos(PersonagemDnd5e personagem, Classe classe, int nivelNaClasse) {
        Subclasse subclasse = caracteristicas.subclasseDe(personagem, classe.codigo()).orElse(null);
        return Progressoes.da(classe).ganhosNo(nivelNaClasse, subclasse);
    }

    private NivelDto mostrar(PersonagemDnd5e p) {
        boolean noMaximo = p.getNivel() >= Experiencia.NIVEL_MAXIMO;
        return new NivelDto(p.getNivel(), p.getAvanco(), p.getXp(),
                noMaximo ? null : Experiencia.xpParaONivel(p.getNivel() + 1), !noMaximo && !faltaXp(p),
                desfaziveis.existsById(chave(p)), noMaximo ? List.of() : opcoes(p));
    }

    /** As classes que já tem primeiro, e depois as outras. */
    private List<NivelDto.OpcaoDeClasse> opcoes(PersonagemDnd5e personagem) {
        DadosDaFicha dados = personagens.dadosDaFicha(personagem);
        Stream<Classe> minhas = dados.classes().stream().map(NivelDeClasse::classe);
        Stream<Classe> outras = Classes.todas().stream().filter(c -> dados.nivelEm(c.codigo()) == 0);
        return Stream.concat(minhas, outras).map(c -> opcao(personagem, dados, c)).toList();
    }

    private NivelDto.OpcaoDeClasse opcao(PersonagemDnd5e personagem, DadosDaFicha dados, Classe classe) {
        int nivel = dados.nivelEm(classe.codigo()) + 1;
        boolean nova = nivel == 1;
        ProgressaoDeClasse progressao = Progressoes.da(classe);
        Multiclasse multiclasse = Multiclasses.da(classe);
        List<Referencia> pericias = !nova ? List.of() : multiclasse.opcoesDePericia().stream()
                .filter(p -> !dados.proficiente(p)).sorted()
                .map(p -> new Referencia(p.name(), p.nome())).toList();
        return new NivelDto.OpcaoDeClasse(classe.codigo(), classe.nome(), classe.dadoDeVida(), nivel, nova,
                progressao.daAumentoNo(nivel), ganhos(personagem, classe, nivel),
                nova ? multiclasse.periciasAEscolher() : 0, pericias,
                nova ? SubidaDeNivel.motivoParaNaoEntrar(dados, classe) : List.of());
    }
}
