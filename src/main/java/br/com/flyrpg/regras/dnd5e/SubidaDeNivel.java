package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.Rolador;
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
        int novoNivel = atual.nivel() + 1;
        ProgressaoDeClasse progressao = Progressoes.da(atual.classe());

        List<String> erros = new ArrayList<>();
        if (pedido.metodoDePv() == null) {
            erros.add("Escolha como ganhar PV: média ou rolagem");
        }
        conferirAumento(progressao, novoNivel, atual.atributos(), pedido.aumento(), erros);
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        int pvDoDado = pvDoDado(atual.classe().dadoDeVida(), pedido.metodoDePv());
        Atributos novosAtributos = pedido.aumento() == null
                ? atual.atributos()
                : pedido.aumento().aplicar(atual.atributos());
        DadosDaFicha novo = atual.noNivel(novoNivel, novosAtributos, atual.pvBase() + pvDoDado);

        Ficha antes = calculadora.calcular(atual);
        Ficha depois = calculadora.calcular(novo);
        return new ResultadoDaSubida(novo, pvDoDado,
                antes.pvMaximo(), depois.pvMaximo(),
                depois.bonusDeProficiencia(), depois.bonusDeProficiencia() > antes.bonusDeProficiencia(),
                progressao.ganhosNo(novoNivel));
    }

    private static void conferirAumento(ProgressaoDeClasse progressao, int novoNivel, Atributos atuais,
                                        AumentoDeAtributo aumento, List<String> erros) {
        if (progressao.daAumentoNo(novoNivel)) {
            if (aumento == null) {
                erros.add("No nível " + novoNivel + " a classe dá Aumento de Valor de Atributo: "
                        + "escolha +2 em um atributo ou +1 em dois");
            } else {
                erros.addAll(aumento.conferir(atuais));
            }
        } else if (aumento != null) {
            erros.add("O nível " + novoNivel + " não dá aumento de atributo nessa classe");
        }
    }

    private int pvDoDado(int dadoDeVida, MetodoDePv metodo) {
        return switch (metodo) {
            case MEDIA -> MetodoDePv.mediaDo(dadoDeVida);
            case ROLAGEM -> rolador.rolar("1d" + dadoDeVida).total();
        };
    }
}
