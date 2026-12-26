package br.com.flyrpg.op;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.op.dto.AgenteDto;
import br.com.flyrpg.op.dto.AgenteProntoDto;
import br.com.flyrpg.op.dto.PedidoDeAgente;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Um agente pronto de cada classe, criado pelas mesmas regras da tela. */
@Service
public class AgentesProntosService {

    record Pronto(String codigo, String resumo, PedidoDeAgente agente) {
    }

    private final Map<String, Pronto> prontos = new LinkedHashMap<>();
    private final AgenteService agentes;

    public AgentesProntosService(AgenteService agentes, JsonMapper json) {
        this.agentes = agentes;
        try (InputStream arquivo = new ClassPathResource("op/prontos.json").getInputStream()) {
            json.readValue(arquivo, new TypeReference<List<Pronto>>() {
            }).forEach(p -> prontos.put(p.codigo(), p));
        } catch (IOException e) {
            throw new IllegalStateException("Faltam os agentes prontos", e);
        }
    }

    public List<AgenteProntoDto> listar() {
        return prontos.values().stream().map(p -> new AgenteProntoDto(p.codigo(), p.agente().nome(), p.agente().classe(),
                p.agente().classe().nome(), CatalogoPronto.UNICO.origem(p.agente().origem()).map(OrigemDoAgente::nome).orElseThrow(),
                p.resumo())).toList();
    }

    /** @param nome o que a pessoa quer dar a ele; vazio para ficar com o do modelo */
    @Transactional
    public AgenteDto criar(long usuarioId, String codigo, String nome) {
        Pronto pronto = prontos.get(codigo);
        if (pronto == null) {
            throw new NaoEncontradoException("Esse agente pronto não existe");
        }
        PedidoDeAgente a = pronto.agente();
        return agentes.criar(usuarioId, nome == null || nome.isBlank() ? a : new PedidoDeAgente(nome.strip(), a.conceito(),
                a.atributos(), a.origem(), a.classe(), a.pericias(), a.peritas(), a.rituais(), a.poderParanormal(), a.itens()));
    }
}
