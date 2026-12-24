package br.com.flyrpg.criacao;

import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.conteudo.ConversorDeDados;
import br.com.flyrpg.regras.dnd5e.EquipamentoInicial;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** O equipamento de cada classe e do Acólito, lido uma vez quando a API sobe. */
@Component
public class EquipamentosIniciais {

    private final Map<String, EquipamentoInicial> porCodigo;

    public EquipamentosIniciais(JsonMapper json, ConversorDeDados conversor) {
        this.porCodigo = ArquivoDoSrd.ler(json, "equipamento-inicial").stream().collect(Collectors.toUnmodifiableMap(
                ArquivoDoSrd.Entrada::codigo,
                e -> conversor.paraRegra(e.codigo(), e.nome(), e.dados(), EquipamentoInicial.class)));
    }

    /** Vazio nos antecedentes que alguém criou: eles não têm uma lista. */
    public Optional<EquipamentoInicial> de(String classeOuAntecedente) {
        return Optional.ofNullable(porCodigo.get(classeOuAntecedente));
    }
}
