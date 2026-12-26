package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.Rolador;

/**
 * Descanso curto (1 hora, gasta dados de vida) e descanso longo (8 horas, recupera quase tudo).
 */
public final class Descanso {

    private final Rolador rolador;

    public Descanso(FonteAleatoria fonte) {
        this.rolador = new Rolador(fonte);
    }

    /** Como o personagem está antes e depois de descansar. As magias são null pra quem não conjura. */
    public record Estado(PontosDeVida pv, ReservaDeDados dadosDeVida, Condicoes condicoes, MagiasDoPersonagem magias) {

        public Estado {
            if (condicoes == null) {
                condicoes = Condicoes.NENHUMA;
            }
        }

        /** De uma classe só. */
        public Estado(PontosDeVida pv, DadosDeVida dadosDeVida, Condicoes condicoes, MagiasDoPersonagem magias) {
            this(pv, new ReservaDeDados(List.of(dadosDeVida)), condicoes, magias);
        }
    }

    /**
     * @param rolagens o que saiu em cada dado de vida, já com a CON (nunca abaixo de 0)
     */
    public record ResultadoDoCurto(Estado estado, List<Integer> rolagens, int pvRecuperados) {

        public ResultadoDoCurto {
            rolagens = List.copyOf(rolagens);
        }
    }

    /**
     * Descanso curto: gasta quantos dados de vida quiser; cada um cura o dado + CON.
     * Os espaços de pacto do Bruxo voltam.
     *
     * @param pvMaximoDaFicha o PV máximo calculado pela ficha (a exaustão é aplicada aqui)
     */
    public ResultadoDoCurto curto(Estado atual, int pvMaximoDaFicha, int modificadorDeCon, int dadosAGastar) {
        if (dadosAGastar < 0) {
            throw new IllegalArgumentException("Quantidade de dados não pode ser negativa");
        }
        return curto(atual, pvMaximoDaFicha, modificadorDeCon, atual.dadosDeVida().osMaiores(dadosAGastar));
    }

    /** @param dadosAGastar faces → quantos */
    public ResultadoDoCurto curto(Estado atual, int pvMaximoDaFicha, int modificadorDeCon,
                                  Map<Integer, Integer> dadosAGastar) {
        if (atual.pv().morto()) {
            throw new RegraVioladaException(List.of("Morto não descansa"));
        }
        ReservaDeDados dados = atual.dadosDeVida().gastar(dadosAGastar);
        int pvMaximo = atual.condicoes().pvMaximoCom(pvMaximoDaFicha);

        List<Integer> rolagens = new ArrayList<>();
        int cura = 0;
        for (Map.Entry<Integer, Integer> pedido : dadosAGastar.entrySet()) {
            for (int i = 0; i < pedido.getValue(); i++) {
                int resultado = Math.max(0, rolador.rolar("1d" + pedido.getKey()).total() + modificadorDeCon);
                rolagens.add(resultado);
                cura += resultado;
            }
        }
        PontosDeVida pv = atual.pv().curar(cura, pvMaximo);
        MagiasDoPersonagem magias = atual.magias() == null ? null : atual.magias().aposDescansoCurto();

        Estado depois = new Estado(pv, dados, atual.condicoes(), magias);
        return new ResultadoDoCurto(depois, rolagens, pv.atual() - atual.pv().atual());
    }

    /**
     * Descanso longo: precisa de pelo menos 1 PV. Volta todo o PV, metade dos dados de vida
     * e todos os espaços de magia; os PV temporários acabam; a exaustão cai 1 nível.
     */
    public Estado longo(Estado atual, int pvMaximoDaFicha) {
        if (atual.pv().morto() || atual.pv().atual() < 1) {
            throw new RegraVioladaException(List.of("Precisa ter pelo menos 1 PV pra aproveitar o descanso longo"));
        }
        Condicoes condicoes = atual.condicoes().menosUmaExaustao();
        int pvMaximo = condicoes.pvMaximoCom(pvMaximoDaFicha);
        PontosDeVida pv = PontosDeVida.cheios(pvMaximo);
        MagiasDoPersonagem magias = atual.magias() == null ? null : atual.magias().aposDescansoLongo();
        return new Estado(pv, atual.dadosDeVida().recuperarNoDescansoLongo(), condicoes, magias);
    }
}
