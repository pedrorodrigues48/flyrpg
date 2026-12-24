package br.com.flyrpg.personagem;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.personagem.dto.FichaDto;
import br.com.flyrpg.personagem.dto.PedidoDePersonagem;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.personagem.dto.RolagemDeAtributosDto;
import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeFicha;
import br.com.flyrpg.regras.dnd5e.CriadorDePersonagem;
import br.com.flyrpg.regras.dnd5e.DadosDaFicha;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.MetodoDeAtributos;
import br.com.flyrpg.regras.dnd5e.PersonagemCriado;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.RolagemDeAtributos;
import br.com.flyrpg.regras.dnd5e.srd.Progressoes;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Criar, listar, ver a ficha e apagar. Só o dono mexe no personagem. */
@Service
public class PersonagemService {

    private final PersonagemRepository personagens;
    private final RolagemDeAtributosRepository rolagensDeAtributos;
    private final CriadorDePersonagem criador;
    private final CalculadoraDeFicha calculadora;
    private final FonteAleatoria fonte;
    private final FonteDoEquipamento equipamentos;
    private final FonteDasCaracteristicas caracteristicas;
    private final OrigemDoPersonagem origens;

    public PersonagemService(PersonagemRepository personagens, RolagemDeAtributosRepository rolagensDeAtributos,
                             CriadorDePersonagem criador, CalculadoraDeFicha calculadora, FonteAleatoria fonte,
                             FonteDoEquipamento equipamentos, FonteDasCaracteristicas caracteristicas,
                             OrigemDoPersonagem origens) {
        this.personagens = personagens;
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
        Personagem salvo = personagens.save(new Personagem(usuarioId, criado, pvMaximo));
        // A raça ou o antecedente que alguém criou pode dar PV
        salvo.ajustarPv(pvMaximo, pvMaximo(salvo));

        if (rolagem != null) {
            rolagem.marcarComoUsada(); // o JPA grava a mudança no fim da transação
        }
        return mostrar(salvo);
    }

    @Transactional(readOnly = true)
    public List<PersonagemDto> meus(long usuarioId) {
        return personagens.findByDonoIdOrderByNomeAsc(usuarioId).stream().map(this::mostrar).toList();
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
    public FichaDto fichaDe(Personagem personagem) {
        return new FichaDto(mostrar(personagem), calcularFicha(personagem),
                proximoNivel(personagem));
    }

    /** Na primeira classe, que é o caminho mais comum. As outras opções estão em GET /nivel. */
    private FichaDto.ProximoNivel proximoNivel(Personagem personagem) {
        String classe = personagem.getClasse().codigo();
        return FichaDto.ProximoNivel.depoisDo(personagem.getNivel(), personagem.nivelEm(classe),
                Progressoes.da(personagem.getClasse()), caracteristicas.subclasseDe(personagem, classe).orElse(null));
    }

    @Transactional
    public void apagar(long personagemId, long usuarioId) {
        personagens.delete(doDono(personagemId, usuarioId));
    }

    /**
     * Busca o personagem e confere se é de quem pediu: 404 se não existe, 403 se é de outro.
     * Os outros módulos (inventário, magias...) usam este método antes de mexer em qualquer coisa.
     * Numa transação que só lê, ninguém espera. Numa que muda, o personagem fica preso até ela acabar.
     */
    @Transactional(readOnly = true)
    public Personagem doDono(long personagemId, long usuarioId) {
        boolean soLeitura = TransactionSynchronizationManager.isCurrentTransactionReadOnly();
        Personagem personagem = (soLeitura ? personagens.findById(personagemId)
                : personagens.paraMudar(List.of(personagemId)).stream().findFirst())
                .orElseThrow(() -> new NaoEncontradoException("Personagem não encontrado"));
        if (!personagem.ehDe(usuarioId)) {
            throw new ProibidoException("Esse personagem não é seu");
        }
        return personagem;
    }

    /** Só para mostrar. Quem chama já conferiu quem pode ver. Para mudar, use {@link #paraMudar}. */
    @Transactional(readOnly = true)
    public List<Personagem> porIds(Collection<Long> ids) {
        return personagens.findAllById(ids);
    }

    /**
     * Para o que muda personagens pela campanha: o dano do mestre, a loja, o baú, o tesouro.
     * Peça todos de uma vez e antes de ler qualquer coisa deles. Quem chama já conferiu quem pode.
     */
    @Transactional
    public List<Personagem> paraMudar(Collection<Long> ids) {
        return ids.isEmpty() ? List.of() : personagens.paraMudar(ids);
    }

    public PersonagemDto mostrar(Personagem personagem) {
        return PersonagemDto.de(personagem, racaDe(personagem), antecedenteDe(personagem));
    }

    public Raca racaDe(Personagem personagem) {
        return origens.raca(personagem);
    }

    public Antecedente antecedenteDe(Personagem personagem) {
        return origens.antecedente(personagem);
    }

    public Ficha calcularFicha(Personagem personagem) {
        return calculadora.calcular(dadosDaFicha(personagem));
    }

    /** Faz uma mudança que mexe na ficha e acerta o PV atual com o máximo novo. */
    @Transactional
    public void mudarFicha(Personagem personagem, Runnable mudanca) {
        int antes = pvMaximo(personagem);
        mudanca.run();
        personagem.ajustarPv(antes, pvMaximo(personagem));
    }

    private int pvMaximo(Personagem personagem) {
        return personagem.getCondicoes().pvMaximoCom(calcularFicha(personagem).pvMaximo());
    }

    /** As escolhas do personagem com o que ele está usando e o que ganhou das classes: a entrada de todas as contas. */
    public DadosDaFicha dadosDaFicha(Personagem personagem) {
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
