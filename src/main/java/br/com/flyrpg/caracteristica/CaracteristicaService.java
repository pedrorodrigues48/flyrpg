package br.com.flyrpg.caracteristica;

import static br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.FERRAMENTAS_DE_LADRAO;

import br.com.flyrpg.caracteristica.dto.CaracteristicasDto;
import br.com.flyrpg.caracteristica.dto.CaracteristicasDto.CaracteristicaDto;
import br.com.flyrpg.caracteristica.dto.CaracteristicasDto.DaClasse;
import br.com.flyrpg.caracteristica.dto.CaracteristicasDto.EscolhaDto;
import br.com.flyrpg.caracteristica.dto.CaracteristicasDto.EscolhidaDto;
import br.com.flyrpg.caracteristica.dto.CaracteristicasDto.SubclasseDto;
import br.com.flyrpg.caracteristica.dto.CaracteristicasDto.UsoDto;
import br.com.flyrpg.caracteristica.dto.OpcoesDto;
import br.com.flyrpg.caracteristica.dto.OpcoesDto.OpcaoDto;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.Referencia;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Caracteristica.Escolha;
import br.com.flyrpg.regras.dnd5e.Caracteristica.TipoDeEscolha;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Contador;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Ganha;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Origem;
import br.com.flyrpg.regras.dnd5e.Efeito.DescansoQueDevolve;
import br.com.flyrpg.regras.dnd5e.GuiaDaClasse;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ver, escolher e usar as características. As regras ficam em CaracteristicasDoPersonagem. */
@Service
public class CaracteristicaService {

    private static final String NOME_DAS_FERRAMENTAS = "Ferramentas de Ladrão";

    private final PersonagemService personagens;
    private final CaracteristicasGuardadas guardadas;
    private final GuiasDasClasses guias;
    private final ConteudoService conteudos;
    private final TracosDaOrigem tracos;

    public CaracteristicaService(PersonagemService personagens, CaracteristicasGuardadas guardadas, GuiasDasClasses guias,
                                 ConteudoService conteudos, TracosDaOrigem tracos) {
        this.personagens = personagens;
        this.guardadas = guardadas;
        this.guias = guias;
        this.conteudos = conteudos;
        this.tracos = tracos;
    }

    @Transactional(readOnly = true)
    public CaracteristicasDto ver(long personagemId, long usuarioId) {
        return mostrar(personagens.doDono(personagemId, usuarioId));
    }

    @Transactional
    public CaracteristicasDto escolherSubclasse(long personagemId, long usuarioId, String codigo) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Conteudo conteudo = conteudos.visivel(TipoDeConteudo.SUBCLASSE, codigo, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Subclasse não encontrada"));
        Subclasse subclasse = conteudos.paraRegra(conteudo, Subclasse.class);
        String classe = subclasse.classe();
        String anterior = personagem.getSubclasse(classe);
        if (codigo.equals(anterior)) {
            return mostrar(personagem);
        }
        if (personagem.nivelEm(classe) == 0) {
            throw new RegraVioladaException(List.of(subclasse.nome() + " não é uma subclasse de " + personagem.nomeDasClasses()));
        }
        GuiaDaClasse guia = guias.da(classe);
        if (personagem.nivelEm(classe) < guia.subclasseNoNivel()) {
            throw new RegraVioladaException(List.of(guia.nome() + " escolhe a subclasse no " + guia.subclasseNoNivel() + "º nível"));
        }
        personagens.mudarFicha(personagem, () -> {
            if (anterior != null) {
                guardadas.guardar(personagem, guardadas.de(personagem).esquecer(anterior));
            }
            personagem.escolherSubclasse(classe, codigo);
        });
        return mostrar(personagem);
    }

    /** O que dá para escolher em uma característica, com o motivo do que ainda não dá. */
    @Transactional(readOnly = true)
    public OpcoesDto opcoes(long personagemId, long usuarioId, String chave) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        CaracteristicasDoPersonagem atuais = guardadas.de(personagem);
        Ganha ganha = atuais.ganha(chave);
        Escolha escolha = ganha.caracteristica().escolha();
        if (escolha == null) {
            throw new RegraVioladaException(List.of(ganha.caracteristica().nome() + " não tem nada para escolher"));
        }
        List<String> escolhidas = ganha.escolhidas();
        List<OpcaoDto> opcoes = switch (escolha.tipo()) {
            case OPCAO -> escolha.opcoes().stream().map(o -> new OpcaoDto(o.codigo(), o.nome(), o.descricao(), null,
                    escolhidas.contains(o.codigo()), atuais.motivoParaNaoPoder(ganha, o).orElse(null))).toList();
            case PERICIA, ESPECIALIZACAO -> {
                Set<Pericia> proficientes = personagens.dadosDaFicha(personagem).proficiencias();
                Stream<OpcaoDto> pericias = Arrays.stream(Pericia.values()).map(p -> new OpcaoDto(p.name(), p.nome(), "", null,
                        escolhidas.contains(p.name()),
                        atuais.motivoParaNaoPoder(ganha, p, proficientes).orElse(null)));
                yield (atuais.aceitaFerramentas(ganha) ? Stream.concat(pericias, Stream.of(new OpcaoDto(
                        FERRAMENTAS_DE_LADRAO, NOME_DAS_FERRAMENTAS, "", null, escolhidas.contains(FERRAMENTAS_DE_LADRAO),
                        atuais.motivoParaNaoPoderFerramentas(ganha).orElse(null)))) : pericias).toList();
            }
            case MAGIA -> conteudos.magiasVisiveis(usuarioId).stream()
                    .filter(m -> escolhidas.contains(m.codigo())
                            || atuais.motivoParaNaoPoder(ganha, m, circuloMaisAlto(ganha)).isEmpty())
                    .sorted(Comparator.comparingInt(Magia::circulo).thenComparing(Magia::nome))
                    .map(m -> new OpcaoDto(m.codigo(), m.nome(), "", m.circulo(), escolhidas.contains(m.codigo()), null))
                    .toList();
        };
        return new OpcoesDto(chave, ganha.caracteristica().nome(), escolha.quantasNo(ganha.origem().nivel()), opcoes);
    }

    @Transactional
    public CaracteristicasDto escolher(long personagemId, long usuarioId, String chave, List<String> opcoes) {
        return mudar(personagemId, usuarioId, personagem -> atuais -> {
            Ganha ganha = atuais.ganha(chave);
            boolean deMagia = ganha.caracteristica().escolha() != null
                    && ganha.caracteristica().escolha().tipo() == TipoDeEscolha.MAGIA;
            Map<String, Magia> magias = deMagia ? conteudos.magias(opcoes, ganha.escolhidas(), usuarioId) : Map.of();
            return atuais.escolher(chave, opcoes, personagens.dadosDaFicha(personagem).proficiencias(), magias,
                    circuloMaisAlto(ganha));
        });
    }

    @Transactional
    public CaracteristicasDto usar(long personagemId, long usuarioId, String chave, int quantidade) {
        return mudar(personagemId, usuarioId, p -> {
            if (p.getCondicoes().incapacitado()) {
                throw new RegraVioladaException(List.of("Quem está incapacitado não pode usar características"));
            }
            return atuais -> atuais.usar(chave, quantidade, valores(p));
        });
    }

    @Transactional
    public CaracteristicasDto devolver(long personagemId, long usuarioId, String chave, int quantidade) {
        return mudar(personagemId, usuarioId, p -> atuais -> atuais.devolver(chave, quantidade, valores(p)));
    }

    @Transactional
    public CaracteristicasDto encerrar(long personagemId, long usuarioId, String chave) {
        return mudar(personagemId, usuarioId, p -> atuais -> atuais.encerrar(chave));
    }

    /** O dono do personagem antigo aceitou: o que a classe dá sozinha passa a entrar nos números. */
    @Transactional
    public CaracteristicasDto aplicar(long personagemId, long usuarioId) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        personagens.mudarFicha(personagem, personagem::porCaracteristicasNaConta);
        return mostrar(personagem);
    }

    // ---------- Para os outros módulos ----------

    @Transactional
    public void descansar(PersonagemDnd5e personagem, DescansoQueDevolve tipo) {
        guardadas.guardar(personagem, guardadas.de(personagem).aposDescanso(tipo));
    }

    /** Quem fica inconsciente ou morre não continua em fúria. */
    @Transactional
    public void encerrarTudo(PersonagemDnd5e personagem) {
        CaracteristicasDoPersonagem atuais = guardadas.de(personagem);
        if (!atuais.estado().ativas().isEmpty()) {
            guardadas.guardar(personagem, atuais.encerrarTudo());
        }
    }

    @Transactional(readOnly = true)
    public Set<String> ativas(PersonagemDnd5e personagem) {
        return guardadas.de(personagem).estado().ativas();
    }

    /** Desfazer: liga de novo o que tinha parado, sem gastar outro uso. */
    @Transactional
    public void voltarAtivas(PersonagemDnd5e personagem, Set<String> ativas) {
        CaracteristicasDoPersonagem atuais = guardadas.de(personagem);
        if (!atuais.estado().ativas().equals(ativas)) {
            guardadas.guardar(personagem, atuais.comAtivas(ativas));
        }
    }

    @Transactional
    public void gastarComMagia(PersonagemDnd5e personagem, String chave) {
        guardadas.guardar(personagem, guardadas.de(personagem).usar(chave, 1, valores(personagem)));
    }

    // ---------- Por dentro ----------

    private CaracteristicasDto mudar(long personagemId, long usuarioId,
                                     Function<PersonagemDnd5e, UnaryOperator<CaracteristicasDoPersonagem>> mudanca) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        CaracteristicasDoPersonagem novas = mudanca.apply(personagem).apply(guardadas.de(personagem));
        personagens.mudarFicha(personagem, () -> guardadas.guardar(personagem, novas));
        return mostrar(personagem);
    }

    private Atributos valores(PersonagemDnd5e personagem) {
        return personagens.calcularFicha(personagem).valores();
    }

    private static int circuloMaisAlto(Ganha ganha) {
        return Classes.porCodigo(ganha.origem().classe()).flatMap(Conjuracoes::da).map(c -> c.espacosNo(ganha.origem().nivel()).circuloMaisAlto()).orElse(0);
    }

    private CaracteristicasDto mostrar(PersonagemDnd5e personagem) {
        CaracteristicasDoPersonagem atuais = guardadas.de(personagem);
        List<Contador> contadores = atuais.contadores(valores(personagem));
        Map<String, String> nomesDasMagias = nomesDasMagias(atuais);
        List<String> pendencias = new ArrayList<>();
        List<DaClasse> classes = new ArrayList<>();
        for (Origem origem : atuais.origens().stream().filter(Origem::daClasse).toList()) {
            GuiaDaClasse guia = guias.da(origem.codigo());
            Optional<Subclasse> subclasse = guardadas.subclasseDe(personagem, origem.codigo());
            boolean podeEscolher = origem.nivel() >= guia.subclasseNoNivel();
            if (podeEscolher && subclasse.isEmpty()) {
                pendencias.add("Escolha: " + guia.nomeDaSubclasse());
            }
            List<CaracteristicaDto> caracteristicas = new ArrayList<>();
            for (Ganha ganha : atuais.ganhas()) {
                if (!ganha.origem().classe().equals(origem.codigo())) {
                    continue;
                }
                if (ganha.faltam() > 0) {
                    pendencias.add(ganha.caracteristica().nome() + ": falta escolher " + ganha.faltam());
                }
                caracteristicas.add(mostrar(ganha, contadores, nomesDasMagias));
            }
            caracteristicas.sort(Comparator.comparingInt(CaracteristicaDto::nivel)); // mantém a ordem dentro do nível
            classes.add(new DaClasse(new Referencia(guia.codigo(), guia.nome()), origem.nivel(), guia.nomeDaSubclasse(),
                    guia.subclasseNoNivel(), subclasse.map(s -> new SubclasseDto(s.codigo(), s.nome(), s.descricao())).orElse(null),
                    podeEscolher, caracteristicas));
        }
        return new CaracteristicasDto(classes,
                semClasse(atuais, Set.of(CaracteristicasDoPersonagem.TALENTOS), contadores, nomesDasMagias),
                Stream.of(semClasse(atuais, Set.of(CaracteristicasDoPersonagem.RACA), contadores, nomesDasMagias),
                        doSrd(CaracteristicasDoPersonagem.RACA, personagem.getCodigoDaRaca()),
                        semClasse(atuais, Set.of(CaracteristicasDoPersonagem.ANTECEDENTE), contadores, nomesDasMagias),
                        doSrd(CaracteristicasDoPersonagem.ANTECEDENTE, personagem.getCodigoDoAntecedente())).flatMap(List::stream).toList(),
                pendencias, atuais.foraDaConta());
    }

    /** Os traços do SRD são só texto: o que eles somam já entrou na ficha pelas regras da raça. */
    private List<CaracteristicaDto> doSrd(String origem, String codigo) {
        return tracos.de(codigo).stream().map(t -> new CaracteristicaDto(origem + "/" + codigo + "/" + t.nome(), t.nome(), 1,
                t.descricao(), false, List.of(), null)).toList();
    }

    private static List<CaracteristicaDto> semClasse(CaracteristicasDoPersonagem atuais, Set<String> origens,
                                                     List<Contador> contadores, Map<String, String> nomesDasMagias) {
        return atuais.ganhas().stream().filter(g -> origens.contains(g.origem().codigo()))
                .map(g -> mostrar(g, contadores, nomesDasMagias)).toList();
    }

    private static CaracteristicaDto mostrar(Ganha ganha, List<Contador> contadores, Map<String, String> nomesDasMagias) {
        String chave = ganha.chave();
        List<UsoDto> usos = contadores.stream().filter(c -> c.chave().equals(chave) || c.chave().startsWith(chave + "/"))
                .map(c -> UsoDto.de(c, c.magia() == null ? c.nome() : nomesDasMagias.getOrDefault(c.magia(), c.magia()))).toList();
        Escolha escolha = ganha.caracteristica().escolha();
        return new CaracteristicaDto(chave, ganha.caracteristica().nome(), ganha.caracteristica().nivel(),
                ganha.caracteristica().descricao(), !ganha.origem().daClasse(), usos,
                escolha == null ? null : new EscolhaDto(escolha.tipo(), escolha.quantasNo(ganha.origem().nivel()), ganha.faltam(),
                        escolhidas(ganha, escolha, nomesDasMagias)));
    }

    private static List<EscolhidaDto> escolhidas(Ganha ganha, Escolha escolha, Map<String, String> nomesDasMagias) {
        return switch (escolha.tipo()) {
            case OPCAO -> ganha.opcoesEscolhidas().stream().map(o -> new EscolhidaDto(o.codigo(), o.nome(), o.descricao())).toList();
            case PERICIA, ESPECIALIZACAO -> ganha.escolhidas().stream()
                    .map(p -> new EscolhidaDto(p, p.equals(FERRAMENTAS_DE_LADRAO) ? NOME_DAS_FERRAMENTAS
                            : Pericia.valueOf(p).nome(), "")).toList();
            case MAGIA -> ganha.escolhidas().stream()
                    .map(m -> new EscolhidaDto(m, nomesDasMagias.getOrDefault(m, m), "")).toList();
        };
    }

    private Map<String, String> nomesDasMagias(CaracteristicasDoPersonagem atuais) {
        Collection<String> codigos = atuais.ganhas().stream()
                .filter(g -> g.caracteristica().escolha() != null && g.caracteristica().escolha().tipo() == TipoDeEscolha.MAGIA)
                .flatMap(g -> g.escolhidas().stream()).collect(Collectors.toCollection(HashSet::new));
        Map<String, String> nomes = new HashMap<>();
        conteudos.emUso(TipoDeConteudo.MAGIA, codigos).forEach(c -> nomes.put(c.getCodigo(), c.getNome()));
        return nomes;
    }
}
