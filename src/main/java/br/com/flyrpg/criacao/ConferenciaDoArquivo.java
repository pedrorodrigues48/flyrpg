package br.com.flyrpg.criacao;

import br.com.flyrpg.caracteristica.GuiasDasClasses;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.ClasseDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Dados;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.EspacoGasto;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.ItemDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Pagina;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Vida;
import br.com.flyrpg.personagem.dto.AtributosDto;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.CriadorDePersonagem;
import br.com.flyrpg.regras.dnd5e.Experiencia;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.retrato.Imagem;
import br.com.flyrpg.retrato.ImagemInvalidaException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

/**
 * Os números que nenhum personagem pode ter, todos de uma vez. Não refaz a história dele (com que pontos cada atributo
 * chegou onde está): isso o arquivo não conta.
 */
@Component
class ConferenciaDoArquivo {

    private static final int ATRIBUTO_MAXIMO = 30;
    private static final int LINHAS_NO_MAXIMO = 1000;
    private static final int VALOR_MAXIMO = 1_000_000;
    private static final int TITULO_MAXIMO = 120;
    private static final int TEXTO_MAXIMO = 20_000;

    private final GuiasDasClasses guias;

    ConferenciaDoArquivo(GuiasDasClasses guias) {
        this.guias = guias;
    }

    boolean jaEscolheSubclasse(ClasseDoArquivo classe) {
        return classe.nivel() >= guias.da(classe.classe()).subclasseNoNivel();
    }

    void conferir(Dados d) {
        List<String> erros = new ArrayList<>();
        if (vazio(d.nome()) || d.nome().strip().length() > CriadorDePersonagem.TAMANHO_MAXIMO_DO_NOME) {
            erros.add("O nome vai de 1 a " + CriadorDePersonagem.TAMANHO_MAXIMO_DO_NOME + " letras");
        }
        faltando(erros, "raca", d.raca());
        faltando(erros, "antecedente", d.antecedente());
        faltando(erros, "atributos", d.atributos());
        faltando(erros, "vida", d.vida());
        classes(d, erros);
        if (d.atributos() != null) {
            atributos(d.atributos(), erros);
        }
        if (d.vida() != null) {
            vida(d.vida(), erros);
        }
        if (d.xp() < 0 || d.xp() > VALOR_MAXIMO) {
            erros.add("O XP vai de 0 a " + VALOR_MAXIMO);
        }
        if (IntStream.of(d.moedas().pc(), d.moedas().pp(), d.moedas().pe(), d.moedas().po(), d.moedas().pl())
                .anyMatch(m -> m > VALOR_MAXIMO)) {
            erros.add("São moedas demais: até " + VALOR_MAXIMO + " de cada");
        }
        listas(d, erros);
        retrato(d.retrato(), erros);
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
    }

    private static void classes(Dados d, List<String> erros) {
        if (d.classes().isEmpty()) {
            erros.add("Falta a classe");
            return;
        }
        Set<String> vistas = new HashSet<>();
        int nivel = 0;
        int pvNoMaximo = 0;
        for (ClasseDoArquivo c : d.classes()) {
            Optional<Classe> classe = Classes.porCodigo(c.classe());
            if (classe.isEmpty()) {
                erros.add("Classe não existe: " + c.classe());
                return;
            }
            if (!vistas.add(c.classe())) {
                erros.add(classe.get().nome() + " aparece duas vezes");
            }
            if (c.nivel() < 1 || c.nivel() > Experiencia.NIVEL_MAXIMO) {
                erros.add("O nível de " + classe.get().nome() + " vai de 1 a " + Experiencia.NIVEL_MAXIMO);
                return;
            }
            if (c.dadosDeVidaGastos() < 0 || c.dadosDeVidaGastos() > c.nivel()) {
                erros.add("Os dados de vida gastos de " + classe.get().nome() + " vão de 0 a " + c.nivel());
            }
            nivel += c.nivel();
            pvNoMaximo += c.nivel() * classe.get().dadoDeVida();
        }
        if (nivel > Experiencia.NIVEL_MAXIMO) {
            erros.add("O nível somado passa de " + Experiencia.NIVEL_MAXIMO);
        } else if (d.pvBase() < nivel || d.pvBase() > pvNoMaximo) {
            erros.add("O pvBase de um personagem destes vai de " + nivel + " a " + pvNoMaximo);
        }
    }

    private static void atributos(AtributosDto a, List<String> erros) {
        if (IntStream.of(a.forca(), a.destreza(), a.constituicao(), a.inteligencia(), a.sabedoria(), a.carisma())
                .anyMatch(v -> v < 1 || v > ATRIBUTO_MAXIMO)) {
            erros.add("Cada atributo vai de 1 a " + ATRIBUTO_MAXIMO);
        }
    }

    private static void vida(Vida v, List<String> erros) {
        int testes = PontosDeVida.TESTES_PRA_DECIDIR;
        if (v.pv() < 0 || v.temporarios() < 0 || v.temporarios() > VALOR_MAXIMO) {
            erros.add("O PV não fica negativo");
        }
        if (v.sucessos() < 0 || v.sucessos() > testes || v.falhas() < 0 || v.falhas() > testes) {
            erros.add("Os testes contra a morte vão de 0 a " + testes);
        }
        if (v.exaustao() < 0 || v.exaustao() > 6) {
            erros.add("A exaustão vai de 0 a 6");
        }
    }

    private static void listas(Dados d, List<String> erros) {
        if (IntStream.of(d.itens().size(), d.diario().size(), d.magias().size(), d.usos().size(), d.escolhas().size(),
                d.idiomas().size(), d.ferramentas().size(), d.talentos().size()).anyMatch(n -> n > LINHAS_NO_MAXIMO)) {
            erros.add("Uma das listas passa de " + LINHAS_NO_MAXIMO + " linhas");
        }
        for (ItemDoArquivo i : d.itens()) {
            if (vazio(i.codigo()) || vazio(i.nome()) || i.nome().length() > ItemNoInventario.TAMANHO_MAXIMO_DO_NOME) {
                erros.add("Cada item precisa de código e de um nome de até " + ItemNoInventario.TAMANHO_MAXIMO_DO_NOME + " letras");
            } else if (i.quantidade() < 1 || i.quantidade() > VALOR_MAXIMO || i.pesoEmLibras() < 0 || i.cargasGastas() < 0
                    || i.cargasGastas() > VALOR_MAXIMO) {
                erros.add(i.nome() + ": a quantidade, o peso ou as cargas não servem");
            }
        }
        for (Pagina p : d.diario()) {
            if (vazio(p.titulo()) || p.titulo().length() > TITULO_MAXIMO || p.texto() == null || p.texto().length() > TEXTO_MAXIMO) {
                erros.add("Cada anotação do diário precisa de um título de até " + TITULO_MAXIMO + " letras e de um texto de até "
                        + TEXTO_MAXIMO);
            }
        }
        if (d.magias().stream().anyMatch(m -> vazio(m.classe()) || vazio(m.magia()))) {
            erros.add("Cada magia precisa da classe e do código");
        }
        if (d.usos().stream().anyMatch(u -> vazio(u.caracteristica()) || u.gastos() < 0)
                || d.escolhas().entrySet().stream().map(Map.Entry::getValue).anyMatch(java.util.Objects::isNull)) {
            erros.add("As escolhas ou os usos das características não servem");
        }
        Set<String> espacos = new HashSet<>();
        for (EspacoGasto e : d.espacosGastos()) {
            if (e.circulo() < 1 || e.circulo() > 9 || e.usados() < 1 || !espacos.add(e.circulo() + " " + e.dePacto())) {
                erros.add("Os espaços gastos vão do 1º ao 9º círculo, uma linha para cada");
            }
        }
    }

    private static void retrato(byte[] imagem, List<String> erros) {
        if (imagem != null) {
            try {
                Imagem.de(imagem);
            } catch (ImagemInvalidaException e) {
                erros.add("O retrato: " + e.getMessage());
            }
        }
    }

    private static void faltando(List<String> erros, String campo, Object valor) {
        if (valor == null || (valor instanceof String texto && texto.isBlank())) {
            erros.add("Falta o campo \"" + campo + "\"");
        }
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
