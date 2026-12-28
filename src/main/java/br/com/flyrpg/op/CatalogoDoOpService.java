package br.com.flyrpg.op;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.ClasseDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.CondicaoDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.OpcaoDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.PatenteDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.PericiaDoOpDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.ProprioDto;
import br.com.flyrpg.op.dto.CatalogoDoOpDto.TipoDeEfeitoDoOpDto;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.op.Ameaca;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.DanoDoOp;
import br.com.flyrpg.regras.op.Efeito;
import br.com.flyrpg.regras.op.HabilidadeDaClasse;
import br.com.flyrpg.regras.op.Patente;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Proficiencia;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O que as telas do OP mostram para escolher. */
@Service
public class CatalogoDoOpService {

    private static final List<TipoDeConteudo> TODOS = Arrays.stream(TipoDeConteudo.values())
            .filter(t -> t.sistema() == Sistema.OP).toList();

    private final ConteudoService conteudos;

    public CatalogoDoOpService(ConteudoService conteudos) {
        this.conteudos = conteudos;
    }

    @Transactional(readOnly = true)
    public CatalogoDoOpDto para(long usuarioId) {
        List<Conteudo> proprios = conteudos.visiveis(TODOS, usuarioId);
        LivroDoPortal livro = new LivroComProprios(proprios, null, conteudos);
        return new CatalogoDoOpDto(
                Arrays.stream(Classe.values()).map(c -> new ClasseDoOpDto(c.name(), c.nome(),
                        CatalogoPronto.UNICO.resumo(c), CatalogoPronto.UNICO.descricao(c), c.pvNoPasso(1),
                        c.pvNoPasso(2) - c.pvNoPasso(1), c.peNoPasso(1), c.sanidadeInicial(), c.sanidadePorNex(),
                        c.proficiencias().stream().sorted().map(Proficiencia::nome).toList(), HabilidadeDaClasse.nome(c),
                        CatalogoPronto.UNICO.descricaoDaHabilidade(c, 1))).toList(),
                Arrays.stream(Pericia.values()).map(p -> new PericiaDoOpDto(p.name(), p.nome(), p.atributo().nome(),
                        p.atributo().sigla(), p.soTreinada(), p.sofreComCarga())).toList(),
                Arrays.stream(Condicao.values()).map(c -> new CondicaoDoOpDto(c.name(), c.nome(),
                        CatalogoPronto.UNICO.descricao(c))).toList(),
                Arrays.stream(Patente.values()).map(p -> new PatenteDoOpDto(p.name(), p.nome(), p.prestigio(), p.credito(),
                        p.porCategoria())).toList(),
                Arrays.stream(Proficiencia.values()).map(p -> new OpcaoDoOpDto(p.name(), p.nome())).toList(),
                Arrays.stream(Efeito.Tipo.values()).filter(t -> t.nome() != null)
                        .map(t -> new TipoDeEfeitoDoOpDto(t.name(), t.nome())).toList(),
                livro.origens(), livro.poderes(), livro.trilhas(), livro.rituais(), livro.armas(), livro.itens(),
                proprios.stream().filter(c -> c.getTipo() == TipoDeConteudo.AMEACA)
                        .map(c -> conteudos.paraRegra(c, Ameaca.class)).toList(),
                Arrays.stream(DanoDoOp.values()).filter(d -> d != DanoDoOp.PERDA_DE_VIDA)
                        .map(d -> new OpcaoDoOpDto(d.name(), d.nome())).toList(),
                Arrays.stream(Ameaca.Tamanho.values()).map(t -> new OpcaoDoOpDto(t.name(), t.nome())).toList(),
                proprios.stream().map(c -> new ProprioDto(c.getCodigo(), c.getId(), c.getNome(),
                        c.ehDe(usuarioId) ? ConteudoDto.DeOnde.MEU : ConteudoDto.DeOnde.CAMPANHA, c.getFonte())).toList());
    }
}
