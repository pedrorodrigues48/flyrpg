package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.Rolador;
import br.com.flyrpg.regras.dnd5e.srd.Multiclasses;
import br.com.flyrpg.regras.dnd5e.srd.Progressoes;

/**
 * Sobe o personagem um nível, seguindo o SRD:
 * PV do dado de vida (média ou rolagem), aumento de atributo nos níveis certos
 * e a lista do que a classe ganha.
 */
public final class SubidaDeNivel {

    private final Rolador rolador;
    private final CalculadoraDeFicha calculadora = new CalculadoraDeFicha();

    public SubidaDeNivel(FonteAleatoria fonte) {
        this.rolador = new Rolador(fonte);
    }

    public ResultadoDaSubida subir(DadosDaFicha atual, PedidoDeSubida pedido) {
        if (atual.nivel() >= Experiencia.NIVEL_MAXIMO) {
            throw new RegraVioladaException(List.of("Já está no nível máximo (" + Experiencia.NIVEL_MAXIMO + ")"));
        }
        Classe classe = pedido.classe() == null ? atual.classe() : pedido.classe();
        boolean nova = atual.nivelEm(classe.codigo()) == 0;
        int nivelNaClasse = atual.nivelEm(classe.codigo()) + 1;
        ProgressaoDeClasse progressao = Progressoes.da(classe);

        List<String> erros = new ArrayList<>();
        if (pedido.metodoDePv() == null) {
            erros.add("Escolha como ganhar PV: média ou rolagem");
        }
        if (nova) {
            erros.addAll(motivoParaNaoEntrar(atual, classe));
        }
        conferirPericias(atual, classe, nova, pedido.pericias(), erros);
        conferirAumento(progressao, nivelNaClasse, atual, pedido, erros);
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        // Regra: na classe nova o 1º nível dá a média ou o dado, e não o dado cheio
        int pvDoDado = pvDoDado(classe.dadoDeVida(), pedido.metodoDePv());
        Atributos novosAtributos = pedido.aumento() == null
                ? atual.atributos()
                : pedido.aumento().aplicar(atual.atributos());
        Set<Pericia> pericias = new HashSet<>(atual.pericias());
        pericias.addAll(pedido.pericias());
        DadosDaFicha novo = atual.com(comMaisUm(atual.classes(), classe), novosAtributos, pericias, atual.pvBase() + pvDoDado);

        Ficha antes = calculadora.calcular(atual);
        Ficha depois = calculadora.calcular(novo);
        return new ResultadoDaSubida(novo, pvDoDado,
                antes.pvMaximo(), depois.pvMaximo(),
                depois.bonusDeProficiencia(), depois.bonusDeProficiencia() > antes.bonusDeProficiencia(),
                progressao.ganhosNo(nivelNaClasse));
    }

    /** Regra: para entrar em outra classe, os atributos precisam servir para as que já tem e para a nova. */
    public static List<String> motivoParaNaoEntrar(DadosDaFicha atual, Classe nova) {
        List<String> falta = new ArrayList<>();
        atual.classes().forEach(c -> falta.addAll(
                Multiclasses.da(c.classe()).faltaEm(atual.atributos(), "Sair de " + c.classe().nome())));
        falta.addAll(Multiclasses.da(nova).faltaEm(atual.atributos(), nova.nome()));
        return falta;
    }

    private static List<NivelDeClasse> comMaisUm(List<NivelDeClasse> classes, Classe classe) {
        List<NivelDeClasse> novas = new ArrayList<>();
        boolean achou = false;
        for (NivelDeClasse c : classes) {
            boolean esta = c.ehDe(classe.codigo());
            achou |= esta;
            novas.add(esta ? new NivelDeClasse(c.classe(), c.nivel() + 1) : c);
        }
        if (!achou) {
            novas.add(new NivelDeClasse(classe, 1));
        }
        return novas;
    }

    private static void conferirPericias(DadosDaFicha atual, Classe classe, boolean nova, Set<Pericia> pedidas,
                                         List<String> erros) {
        Multiclasse multiclasse = Multiclasses.da(classe);
        int quantas = nova ? multiclasse.periciasAEscolher() : 0;
        if (pedidas.size() != quantas) {
            erros.add(quantas == 0 ? "Este nível não dá perícia para escolher"
                    : "Escolha " + quantas + " perícia de " + classe.nome());
            return;
        }
        for (Pericia pericia : pedidas) {
            if (!multiclasse.opcoesDePericia().contains(pericia)) {
                erros.add(pericia.nome() + " não está na lista de " + classe.nome());
            } else if (atual.proficiente(pericia)) {
                erros.add("Você já tem proficiência em " + pericia.nome());
            }
        }
    }

    private static void conferirAumento(ProgressaoDeClasse progressao, int nivelNaClasse, DadosDaFicha atual,
                                        PedidoDeSubida pedido, List<String> erros) {
        AumentoDeAtributo aumento = pedido.aumento();
        Talento talento = pedido.talento();
        if (progressao.daAumentoNo(nivelNaClasse)) {
            if (aumento == null && talento == null) {
                erros.add("No nível " + nivelNaClasse + " a classe dá Aumento de Valor de Atributo: "
                        + "escolha +2 em um atributo, +1 em dois ou um talento");
            } else if (aumento != null && talento != null) {
                erros.add("Escolha o aumento de atributo ou o talento, não os dois");
            } else if (aumento != null) {
                erros.addAll(aumento.conferir(atual.atributos()));
            } else {
                erros.addAll(talento.faltaEm(atual.atributosComEfeitos(), conjura(atual)));
            }
        } else if (aumento != null || talento != null) {
            erros.add("O nível " + nivelNaClasse + " não dá aumento de atributo nessa classe");
        }
    }

    private static boolean conjura(DadosDaFicha dados) {
        return !Multiclasse.espacos(dados.classes()).espacos().maximo().isEmpty();
    }

    private int pvDoDado(int dadoDeVida, MetodoDePv metodo) {
        return switch (metodo) {
            case MEDIA -> MetodoDePv.mediaDo(dadoDeVida);
            case ROLAGEM -> rolador.rolar("1d" + dadoDeVida).total();
        };
    }
}
