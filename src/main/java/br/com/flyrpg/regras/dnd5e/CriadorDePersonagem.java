package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.srd.Antecedentes;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Confere todas as regras da criação e monta o personagem de nível 1.
 * Se algo estiver errado, junta todos os erros numa RegraVioladaException.
 */
public final class CriadorDePersonagem {

    public static final int TAMANHO_MAXIMO_DO_NOME = 60;

    /** Só com o que o SRD traz. */
    public PersonagemCriado criar(PedidoDeCriacao pedido) {
        return criar(pedido, Racas::porCodigo, Antecedentes::porCodigo);
    }

    /** @param racas,antecedentes de onde vêm: as do SRD e as que a pessoa pode ver */
    public PersonagemCriado criar(PedidoDeCriacao pedido, Function<String, Optional<Raca>> racas,
                                  Function<String, Optional<Antecedente>> antecedentes) {
        List<String> erros = new ArrayList<>();

        conferirNome(pedido.nome(), erros);
        Optional<Raca> raca = buscar(racas.apply(pedido.raca()), "Raça", pedido.raca(), erros);
        Optional<Classe> classe = buscar(Classes.porCodigo(pedido.classe()), "Classe", pedido.classe(), erros);
        Optional<Antecedente> antecedente = buscar(
                antecedentes.apply(pedido.antecedente()), "Antecedente", pedido.antecedente(), erros);

        conferirAtributos(pedido, erros);
        raca.ifPresent(r -> conferirEscolhasDaRaca(r, pedido, erros));
        Set<Pericia> prontas = EnumSet.noneOf(Pericia.class);
        raca.ifPresent(r -> prontas.addAll(r.pericias()));
        antecedente.ifPresent(a -> prontas.addAll(a.pericias()));
        classe.ifPresent(c -> conferirPericiasDaClasse(c, prontas, pedido, erros));
        if (raca.isPresent() && antecedente.isPresent()) {
            conferirRepeticoes(prontas, pedido, erros);
        }

        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        return montar(pedido, raca.get(), classe.get(), antecedente.get());
    }

    private void conferirNome(String nome, List<String> erros) {
        if (nome == null || nome.isBlank()) {
            erros.add("Dê um nome ao personagem");
        } else if (nome.trim().length() > TAMANHO_MAXIMO_DO_NOME) {
            erros.add("O nome pode ter no máximo " + TAMANHO_MAXIMO_DO_NOME + " letras");
        }
    }

    private <T> Optional<T> buscar(Optional<T> achado, String oQue, String codigo, List<String> erros) {
        if (achado.isEmpty()) {
            erros.add(oQue + " não existe: " + codigo);
        }
        return achado;
    }

    private void conferirAtributos(PedidoDeCriacao pedido, List<String> erros) {
        if (pedido.metodo() == null) {
            erros.add("Escolha um método de atributos");
            return;
        }
        if (pedido.atributosBase() == null) {
            erros.add("Informe os atributos");
            return;
        }
        switch (pedido.metodo()) {
            case VALORES_PADRAO -> Distribuicao.conferir(ValoresPadrao.VALORES, pedido.atributosBase())
                    .ifPresent(erros::add);
            case COMPRA_DE_PONTOS -> erros.addAll(CompraDePontos.conferir(pedido.atributosBase()));
            case ROLAGEM -> conferirRolagem(pedido, erros);
        }
    }

    private void conferirRolagem(PedidoDeCriacao pedido, List<String> erros) {
        List<Integer> rolados = pedido.valoresRolados();
        boolean formatoValido = rolados.size() == 6 && rolados.stream().allMatch(v -> v >= 3 && v <= 18);
        if (!formatoValido) {
            erros.add("A rolagem precisa de seis valores entre 3 e 18");
            return;
        }
        Distribuicao.conferir(rolados, pedido.atributosBase()).ifPresent(erros::add);
    }

    private void conferirEscolhasDaRaca(Raca raca, PedidoDeCriacao pedido, List<String> erros) {
        Set<Atributo> escolhidos = pedido.atributosEscolhidosDaRaca();
        if (escolhidos.size() != raca.atributosAEscolher()) {
            erros.add(raca.atributosAEscolher() == 0
                    ? raca.nome() + " não escolhe atributo pra ganhar +1: os bônus da raça já vêm prontos"
                    : raca.nome() + " escolhe " + quantos(raca.atributosAEscolher(), "atributo", "atributos")
                            + " pra ganhar +1, vieram " + escolhidos.size());
        }
        for (Atributo atributo : escolhidos) {
            if (raca.atributosProibidosNaEscolha().contains(atributo)) {
                erros.add(raca.nome() + " não pode escolher " + atributo.sigla() + " pro +1");
            }
        }
        if (pedido.periciasDaRaca().size() != raca.periciasAEscolher()) {
            erros.add(raca.periciasAEscolher() == 0
                    ? raca.nome() + " não escolhe perícia: as da raça já vêm prontas"
                    : raca.nome() + " escolhe " + quantos(raca.periciasAEscolher(), "perícia", "perícias")
                            + ", vieram " + pedido.periciasDaRaca().size());
        }
    }

    private static String quantos(int quantidade, String singular, String plural) {
        return quantidade + " " + (quantidade == 1 ? singular : plural);
    }

    /** Regra: quem já sabe quase tudo da lista da classe escolhe qualquer outra no lugar. */
    public static Set<Pericia> opcoesDaClasse(Classe classe, Set<Pericia> jaSabe) {
        long livres = classe.opcoesDePericia().stream().filter(p -> !jaSabe.contains(p)).count();
        return livres >= classe.periciasAEscolher() ? classe.opcoesDePericia() : EnumSet.allOf(Pericia.class);
    }

    private void conferirPericiasDaClasse(Classe classe, Set<Pericia> prontas, PedidoDeCriacao pedido, List<String> erros) {
        Set<Pericia> escolhidas = pedido.periciasDaClasse();
        if (escolhidas.size() != classe.periciasAEscolher()) {
            erros.add(classe.nome() + " escolhe " + classe.periciasAEscolher()
                    + " perícias, vieram " + escolhidas.size());
        }
        Set<Pericia> opcoes = opcoesDaClasse(classe, prontas);
        for (Pericia pericia : escolhidas) {
            if (!opcoes.contains(pericia)) {
                erros.add(pericia.nome() + " não está na lista de perícias de " + classe.nome());
            }
        }
    }

    /** Regra: a mesma perícia não pode vir de duas fontes; escolha outra no lugar. */
    private void conferirRepeticoes(Set<Pericia> prontas, PedidoDeCriacao pedido, List<String> erros) {
        for (Pericia pericia : pedido.periciasDaClasse()) {
            if (prontas.contains(pericia)) {
                erros.add(pericia.nome() + " já vem da raça ou do antecedente: escolha outra");
            }
        }
        for (Pericia pericia : pedido.periciasDaRaca()) {
            if (prontas.contains(pericia)) {
                erros.add(pericia.nome() + " já vem da raça ou do antecedente: escolha outra");
            } else if (pedido.periciasDaClasse().contains(pericia)) {
                erros.add(pericia.nome() + " foi escolhida duas vezes");
            }
        }
    }

    private PersonagemCriado montar(PedidoDeCriacao pedido, Raca raca, Classe classe,
                                    Antecedente antecedente) {
        Atributos atributos = pedido.atributosBase();
        for (Map.Entry<Atributo, Integer> bonus : raca.bonusDeAtributo().entrySet()) {
            atributos = atributos.somar(bonus.getKey(), bonus.getValue());
        }
        for (Atributo escolhido : pedido.atributosEscolhidosDaRaca()) {
            atributos = atributos.somar(escolhido, 1);
        }

        Set<Pericia> pericias = EnumSet.noneOf(Pericia.class);
        pericias.addAll(raca.pericias());
        pericias.addAll(antecedente.pericias());
        pericias.addAll(pedido.periciasDaClasse());
        pericias.addAll(pedido.periciasDaRaca());

        return new PersonagemCriado(pedido.nome().trim(), raca, classe, antecedente,
                1, atributos, pericias, classe.salvaguardas(), classe.dadoDeVida());
    }
}
