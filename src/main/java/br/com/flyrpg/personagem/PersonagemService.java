package br.com.flyrpg.personagem;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.personagem.dto.FichaDto;
import br.com.flyrpg.personagem.dto.PedidoDePersonagem;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.personagem.dto.RolagemDeAtributosDto;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeFicha;
import br.com.flyrpg.regras.dnd5e.CriadorDePersonagem;
import br.com.flyrpg.regras.dnd5e.DadosDaFicha;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.MetodoDeAtributos;
import br.com.flyrpg.regras.dnd5e.PersonagemCriado;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.RolagemDeAtributos;
import br.com.flyrpg.regras.dnd5e.srd.Progressoes;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O personagem de D&D: criar, listar e ver a ficha. Só o dono mexe nele. */
@Service
public class PersonagemService {

    private final PersonagemRepository personagens;
    private final Personagens todos;
    private final RolagemDeAtributosRepository rolagensDeAtributos;
    private final CriadorDePersonagem criador;
    private final CalculadoraDeFicha calculadora;
    private final FonteAleatoria fonte;
    private final FonteDoEquipamento equipamentos;
    private final FonteDasCaracteristicas caracteristicas;
    private final OrigemDoPersonagem origens;

    public PersonagemService(PersonagemRepository personagens, Personagens todos, RolagemDeAtributosRepository rolagensDeAtributos,
                             CriadorDePersonagem criador, CalculadoraDeFicha calculadora, FonteAleatoria fonte,
                             FonteDoEquipamento equipamentos, FonteDasCaracteristicas caracteristicas,
                             OrigemDoPersonagem origens) {
        this.personagens = personagens;
        this.todos = todos;
        this.rolagensDeAtributos = rolagensDeAtributos;
        this.criador = criador;
        this.calculadora = calculadora;
        this.fonte = fonte;
        this.equipamentos = equipamentos;
        this.caracteristicas = caracteristicas;
        this.origens = origens;
    }

    @Transactional
    public RolagemDeAtributosDto rolarAtributos(long usuarioId) {
        RolagemDeAtributosSalva rolagem = new RolagemDeAtributosSalva(usuarioId, RolagemDeAtributos.rolar(fonte));
        return RolagemDeAtributosDto.de(rolagensDeAtributos.save(rolagem));
    }

    @Transactional
    public PersonagemDto criar(long usuarioId, PedidoDePersonagem pedido) {
        RolagemDeAtributosSalva rolagem = pedido.metodo() == MetodoDeAtributos.ROLAGEM
                ? rolagemParaUsar(usuarioId, pedido.rolagemDeAtributosId())
                : null;
        List<Integer> valoresRolados = rolagem == null ? List.of() : rolagem.numeros();

        PersonagemCriado criado = criador.criar(pedido.paraRegras(valoresRolados),
                codigo -> origens.racaVisivel(codigo, usuarioId), codigo -> origens.antecedenteVisivel(codigo, usuarioId));
        int pvMaximo = calculadora.calcular(DadosDaFicha.de(criado)).pvMaximo();
        PersonagemDnd5e salvo = personagens.save(new PersonagemDnd5e(usuarioId, criado, pvMaximo));
        // A raça ou o antecedente que alguém criou pode dar PV
        salvo.ajustarPv(pvMaximo, pvMaximo(salvo));

        if (rolagem != null) {
            rolagem.marcarComoUsada(); // o JPA grava a mudança no fim da transação
        }
        return mostrar(salvo);
    }

    @Transactional(readOnly = true)
    public List<PersonagemDto> meus(long usuarioId) {
        return personagens.findByDonoIdAndSistemaOrderByNomeAsc(usuarioId, Sistema.DND_5E).stream()
                .map(PersonagemDnd5e::de).map(this::mostrar).toList();
    }

    @Transactional(readOnly = true)
    public PersonagemDto buscar(long personagemId, long usuarioId) {
        return mostrar(doDono(personagemId, usuarioId));
    }

    @Transactional(readOnly = true)
    public FichaDto ficha(long personagemId, long usuarioId) {
        return fichaDe(doDono(personagemId, usuarioId));
    }

    /** Quem chama confere que a pessoa pode ver. */
    @Transactional(readOnly = true)
    public FichaDto fichaDe(PersonagemDnd5e personagem) {
        return new FichaDto(mostrar(personagem), calcularFicha(personagem),
                proximoNivel(personagem));
    }

    /** Na primeira classe, que é o caminho mais comum. As outras opções estão em GET /nivel. */
    private FichaDto.ProximoNivel proximoNivel(PersonagemDnd5e personagem) {
        String classe = personagem.getClasse().codigo();
        return FichaDto.ProximoNivel.depoisDo(personagem.getNivel(), personagem.nivelEm(classe),
                Progressoes.da(personagem.getClasse()), caracteristicas.subclasseDe(personagem, classe).orElse(null));
    }

    /** Como em {@link Personagens#doDono}. O personagem de outro sistema, aqui, não existe: 404. */
    @Transactional(readOnly = true)
    public PersonagemDnd5e doDono(long personagemId, long usuarioId) {
        return PersonagemDnd5e.de(todos.doDono(personagemId, usuarioId));
    }

    /** Como em {@link Personagens#paraMudar}. */
    @Transactional
    public List<PersonagemDnd5e> paraMudar(Collection<Long> ids) {
        return todos.paraMudar(ids).stream().map(PersonagemDnd5e::de).toList();
    }

    public PersonagemDto mostrar(PersonagemDnd5e personagem) {
        return PersonagemDto.de(personagem, racaDe(personagem), antecedenteDe(personagem));
    }

    public Raca racaDe(PersonagemDnd5e personagem) {
        return origens.raca(personagem);
    }

    public Antecedente antecedenteDe(PersonagemDnd5e personagem) {
        return origens.antecedente(personagem);
    }

    public Ficha calcularFicha(PersonagemDnd5e personagem) {
        return calculadora.calcular(dadosDaFicha(personagem));
    }

    /** Faz uma mudança que mexe na ficha e acerta o PV atual com o máximo novo. */
    @Transactional
    public void mudarFicha(PersonagemDnd5e personagem, Runnable mudanca) {
        int antes = pvMaximo(personagem);
        mudanca.run();
        personagem.ajustarPv(antes, pvMaximo(personagem));
    }

    private int pvMaximo(PersonagemDnd5e personagem) {
        return personagem.getCondicoes().pvMaximoCom(calcularFicha(personagem).pvMaximo());
    }

    /** As escolhas do personagem com o que ele está usando e o que ganhou das classes: a entrada de todas as contas. */
    public DadosDaFicha dadosDaFicha(PersonagemDnd5e personagem) {
        return personagem.dadosDaFicha(racaDe(personagem), equipamentos.vestidoPor(personagem.getId()), caracteristicas.de(personagem));
    }

    private RolagemDeAtributosSalva rolagemParaUsar(long usuarioId, Long rolagemId) {
        if (rolagemId == null) {
            throw new RegraVioladaException(List.of("No método de rolagem, os dados são rolados pelo FlyRPG: "
                    + "role em POST /api/personagens/rolagens-de-atributos e mande o id em rolagemDeAtributosId"));
        }
        RolagemDeAtributosSalva rolagem = rolagensDeAtributos.findById(rolagemId)
                .filter(encontrada -> encontrada.getUsuarioId() == usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Rolagem de atributos não encontrada"));
        if (rolagem.isUsada()) {
            throw new RegraVioladaException(List.of("Essa rolagem de atributos já foi usada em outro personagem"));
        }
        return rolagem;
    }
}
