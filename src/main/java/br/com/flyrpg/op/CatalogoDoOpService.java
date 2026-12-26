package br.com.flyrpg.op;

import br.com.flyrpg.op.dto.CatalogoDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.ClasseDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.CondicaoDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.OpcaoDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.PatenteDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.PericiaDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.TipoDeEfeitoDoOpDto;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.Efeito;
import br.com.flyrpg.regras.op.HabilidadeDaClasse;
import br.com.flyrpg.regras.op.Patente;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Proficiencia;
import java.util.Arrays;
import org.springframework.stereotype.Service;

/** O que as telas do OP mostram para escolher. */
@Service
public class CatalogoDoOpService {

    public CatalogoDoOpDto para(long usuarioId) {
        CatalogoPronto pronto = CatalogoPronto.UNICO;
        return new CatalogoDoOpDto(
                Arrays.stream(Classe.values()).map(c -> new ClasseDoOpDto(c.name(), c.nome(), c.descricao(), c.pvNoPasso(1),
                        c.pvNoPasso(2) - c.pvNoPasso(1), c.peNoPasso(1), c.sanidadeInicial(), c.sanidadePorNex(),
                        c.proficiencias().stream().sorted().map(Proficiencia::nome).toList(), HabilidadeDaClasse.nome(c),
                        HabilidadeDaClasse.descricao(c, 1))).toList(),
                Arrays.stream(Pericia.values()).map(p -> new PericiaDoOpDto(p.name(), p.nome(), p.atributo().nome(),
                        p.atributo().sigla(), p.soTreinada(), p.sofreComCarga())).toList(),
                Arrays.stream(Condicao.values()).map(c -> new CondicaoDoOpDto(c.name(), c.nome(), c.descricao())).toList(),
                Arrays.stream(Patente.values()).map(p -> new PatenteDoOpDto(p.name(), p.nome(), p.prestigio(), p.credito(),
                        p.porCategoria())).toList(),
                Arrays.stream(Proficiencia.values()).map(p -> new OpcaoDoOpDto(p.name(), p.nome())).toList(),
                Arrays.stream(Efeito.Tipo.values()).filter(t -> t.nome() != null)
                        .map(t -> new TipoDeEfeitoDoOpDto(t.name(), t.nome())).toList(),
                pronto.origens(), pronto.poderes(), pronto.trilhas(), pronto.rituais(), pronto.armas(), pronto.itens());
    }
}
