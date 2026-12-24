package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;

/**
 * Um traço ou uma ação de monstro.
 *
 * @param uso         "Recarga 5–6", "3/dia"; null se pode usar sempre
 * @param ataque      o bônus para acertar; null se não é um ataque
 * @param salvaguarda a que o alvo faz; null se não tem
 * @param danos       o que dá para rolar; vazio se não causa dano
 */
public record Habilidade(String nome, Onde onde, String uso, String descricao, Integer ataque,
                         Salvaguarda salvaguarda, List<DanoDaHabilidade> danos) {

    public enum Onde { TRACO, ACAO, REACAO, LENDARIA }

    public enum AoPassar { METADE, NADA }

    public record Salvaguarda(Atributo atributo, int cd, AoPassar aoPassar) {
        public Salvaguarda {
            aoPassar = aoPassar == null ? AoPassar.NADA : aoPassar;
            if (atributo == null) {
                throw new IllegalArgumentException("Diga o atributo da salvaguarda");
            }
        }
    }

    /** @param tipo null quando é o mesmo da arma ("mais 2d6 de dano") */
    public record DanoDaHabilidade(String dados, TipoDeDano tipo, Quando quando) {

        /** Se vale junto, só para quem falha na salvaguarda, no lugar do primeiro (duas mãos) ou só em certos casos. */
        public enum Quando { SEMPRE, SALVAGUARDA, ALTERNATIVA, EXTRA }

        public DanoDaHabilidade {
            quando = quando == null ? Quando.SEMPRE : quando;
            if (dados == null || dados.isBlank()) {
                throw new IllegalArgumentException("Informe os dados do dano, como 1d6+2");
            }
            dados = dados.strip();
            Dano.conferir(Dano.critico(dados));
        }

        /** Regra: no crítico dobram os dados do ataque; o dano que depende da salvaguarda não faz parte dele. */
        public String expressao(boolean critico) {
            return critico && quando != Quando.SALVAGUARDA ? Dano.critico(dados) : dados;
        }
    }

    public Habilidade {
        nome = nome == null ? "" : nome.strip();
        onde = onde == null ? Onde.ACAO : onde;
        uso = uso == null || uso.isBlank() ? null : uso.strip();
        descricao = descricao == null ? "" : descricao.strip();
        danos = danos == null ? List.of() : List.copyOf(danos);
    }

    List<String> erros() {
        List<String> erros = new ArrayList<>();
        if (nome.isEmpty() || nome.length() > 80) {
            erros.add("Dê um nome de até 80 caracteres a cada traço e ação");
        }
        if (uso != null && uso.length() > 60) {
            erros.add("O uso pode ter até 60 caracteres, como \"Recarga 5–6\"");
        }
        if (descricao.length() > 5_000) {
            erros.add("O texto de cada traço ou ação pode ter até 5 mil caracteres");
        }
        if (ataque != null && (ataque < -10 || ataque > 30)) {
            erros.add("O bônus de ataque vai de -10 a +30");
        }
        if (salvaguarda != null && (salvaguarda.cd() < 1 || salvaguarda.cd() > 40)) {
            erros.add("A CD da salvaguarda vai de 1 a 40");
        }
        if (danos.size() > 6) {
            erros.add("Cada ação pode ter até 6 danos");
        }
        return erros;
    }
}
