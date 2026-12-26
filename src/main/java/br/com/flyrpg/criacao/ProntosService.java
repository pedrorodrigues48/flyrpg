package br.com.flyrpg.criacao;

import br.com.flyrpg.caracteristica.CaracteristicaService;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.criacao.dto.PedidoDeCriacaoCompleta;
import br.com.flyrpg.criacao.dto.ProntoDto;
import br.com.flyrpg.magia.MagiaService;
import br.com.flyrpg.magia.dto.PedidoDeMagias;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.PedidoDePersonagem;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import br.com.flyrpg.saber.SaberService;
import br.com.flyrpg.saber.dto.PedidoDeSaberes;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Personagens de 1º nível com tudo escolhido, um por classe. Cada um é criado pelas mesmas regras da tela:
 * se um dia um deles deixar de valer, o ProntosApiTest acusa.
 */
@Service
public class ProntosService {

    /**
     * @param resumo   o jeito de jogar, em uma frase
     * @param escolhas chave da característica → as opções; em ordem, porque uma pode depender da outra
     */
    record Pronto(String codigo, String resumo, PedidoDeCriacaoCompleta criacao, String subclasse,
                  LinkedHashMap<String, List<String>> escolhas, Set<String> truques, Set<String> magias,
                  Set<String> idiomas, Set<String> ferramentas) {

        Pronto {
            escolhas = escolhas == null ? new LinkedHashMap<>() : escolhas;
            idiomas = idiomas == null ? Set.of() : idiomas;
            ferramentas = ferramentas == null ? Set.of() : ferramentas;
        }
    }

    private final Map<String, Pronto> prontos = new LinkedHashMap<>();
    private final CriacaoService criacao;
    private final PersonagemService personagens;
    private final CaracteristicaService caracteristicas;
    private final MagiaService magias;
    private final SaberService saberes;

    public ProntosService(CriacaoService criacao, PersonagemService personagens, CaracteristicaService caracteristicas,
                          MagiaService magias, SaberService saberes, JsonMapper json) {
        this.criacao = criacao;
        this.personagens = personagens;
        this.caracteristicas = caracteristicas;
        this.magias = magias;
        this.saberes = saberes;
        try (InputStream arquivo = new ClassPathResource("prontos.json").getInputStream()) {
            json.readValue(arquivo, new TypeReference<List<Pronto>>() {
            }).forEach(p -> prontos.put(p.codigo(), p));
        } catch (IOException e) {
            throw new IllegalStateException("Faltam os personagens prontos", e);
        }
    }

    public List<ProntoDto> listar() {
        return prontos.values().stream().map(p -> {
            PedidoDePersonagem quem = p.criacao().personagem();
            return new ProntoDto(p.codigo(), quem.nome(), Racas.porCodigo(quem.raca()).orElseThrow().nome(),
                    Classes.porCodigo(quem.classe()).orElseThrow().nome(), p.resumo());
        }).toList();
    }

    /** @param nome o que a pessoa quer dar a ele; vazio para ficar com o do modelo */
    @Transactional
    public PersonagemDto criar(long usuarioId, String codigo, String nome) {
        Pronto pronto = prontos.get(codigo);
        if (pronto == null) {
            throw new NaoEncontradoException("Esse personagem pronto não existe");
        }
        PedidoDePersonagem p = pronto.criacao().personagem();
        PedidoDePersonagem pedido = nome == null || nome.isBlank() ? p : new PedidoDePersonagem(nome, p.raca(), p.classe(),
                p.antecedente(), p.metodo(), p.atributos(), null, p.periciasDaClasse(), p.periciasDaRaca(), p.atributosDaRaca());
        long id = criacao.criar(usuarioId, new PedidoDeCriacaoCompleta(pedido, pronto.criacao().equipamento())).id();
        if (pronto.subclasse() != null) {
            caracteristicas.escolherSubclasse(id, usuarioId, pronto.subclasse());
        }
        pronto.escolhas().forEach((chave, opcoes) -> caracteristicas.escolher(id, usuarioId, chave, opcoes));
        if (pronto.truques() != null) {
            magias.escolher(id, usuarioId, null, new PedidoDeMagias(pronto.truques(), pronto.magias()));
        }
        saberes.escolher(id, usuarioId, new PedidoDeSaberes(pronto.idiomas(), pronto.ferramentas()));
        return personagens.buscar(id, usuarioId);
    }
}
