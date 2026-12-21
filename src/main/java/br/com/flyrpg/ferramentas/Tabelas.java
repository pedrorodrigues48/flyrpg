package br.com.flyrpg.ferramentas;

import java.util.List;

/** Tabelas de consulta rápida do SRD 5.1, em português e em unidades métricas. */
public final class Tabelas {

    /** Uma tabela: título, colunas e linhas de texto. */
    public record Tabela(String codigo, String titulo, String nota, List<String> colunas, List<List<String>> linhas) {
    }

    private static final List<Tabela> TODAS = List.of(
            new Tabela("cd", "Classes de Dificuldade típicas", "Para testes de atributo e salvaguardas.",
                    List.of("Tarefa", "CD"),
                    List.of(List.of("Muito fácil", "5"), List.of("Fácil", "10"), List.of("Média", "15"),
                            List.of("Difícil", "20"), List.of("Muito difícil", "25"), List.of("Quase impossível", "30"))),
            new Tabela("cobertura", "Cobertura", "Vale para CA e salvaguardas de Destreza contra o que vem do outro lado.",
                    List.of("Cobertura", "Efeito"),
                    List.of(List.of("Meia cobertura", "+2 na CA e nas salvaguardas de Destreza"),
                            List.of("Três quartos de cobertura", "+5 na CA e nas salvaguardas de Destreza"),
                            List.of("Cobertura total", "Não pode ser alvo direto de ataques ou magias"))),
            new Tabela("viagem", "Ritmo de viagem", "Em terreno normal, por um grupo a pé.",
                    List.of("Ritmo", "Por minuto", "Por hora", "Por dia", "Efeito"),
                    List.of(List.of("Rápido", "120 m", "6 km", "48 km", "−5 na Sabedoria (Percepção) passiva"),
                            List.of("Normal", "90 m", "4,5 km", "38 km", "—"),
                            List.of("Lento", "60 m", "3 km", "29 km", "Pode andar furtivamente"))),
            new Tabela("tamanho", "Tamanho das criaturas", "O espaço que a criatura ocupa em combate.",
                    List.of("Tamanho", "Espaço"),
                    List.of(List.of("Miúdo", "0,75 m × 0,75 m"), List.of("Pequeno", "1,5 m × 1,5 m"),
                            List.of("Médio", "1,5 m × 1,5 m"), List.of("Grande", "3 m × 3 m"),
                            List.of("Enorme", "4,5 m × 4,5 m"), List.of("Imenso", "6 m × 6 m ou mais"))),
            new Tabela("queda", "Queda", "Ao fim da queda, a criatura sofre o dano e fica caída, a menos que evite o dano.",
                    List.of("Distância", "Dano de concussão"),
                    List.of(List.of("3 m", "1d6"), List.of("6 m", "2d6"), List.of("9 m", "3d6"), List.of("30 m", "10d6"),
                            List.of("60 m ou mais", "20d6 (o máximo)"))));

    private Tabelas() {
    }

    public static List<Tabela> todas() {
        return TODAS;
    }
}
