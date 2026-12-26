package br.com.flyrpg.caracteristica;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.personagem.FonteDasCaracteristicas;
import br.com.flyrpg.personagem.OrigemDoPersonagem;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.regras.dnd5e.Caracteristica;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Estado;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Origem;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.NivelDeClasse;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import br.com.flyrpg.regras.dnd5e.Talento;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Lê e grava o que o personagem escolheu, gastou e tem ativo. */
@Component
public class CaracteristicasGuardadas implements FonteDasCaracteristicas {

    private final EscolhaGuardadaRepository escolhas;
    private final UsoGuardadoRepository usos;
    private final ConteudoService conteudos;
    private final GuiasDasClasses guias;
    private final OrigemDoPersonagem origem;

    public CaracteristicasGuardadas(EscolhaGuardadaRepository escolhas, UsoGuardadoRepository usos,
                                    ConteudoService conteudos, GuiasDasClasses guias, OrigemDoPersonagem origem) {
        this.escolhas = escolhas;
        this.usos = usos;
        this.conteudos = conteudos;
        this.guias = guias;
        this.origem = origem;
    }

    @Override
    public CaracteristicasDoPersonagem de(PersonagemDnd5e personagem) {
        return new CaracteristicasDoPersonagem(origens(personagem), estado(personagem.getId()),
                personagem.isCaracteristicasNaConta());
    }

    @Override
    public CaracteristicasDoPersonagem deNovo(Classe classe, Optional<Caracteristica> daRaca,
                                              Optional<Caracteristica> doAntecedente) {
        List<Origem> origens = new ArrayList<>();
        origens.add(Origem.de(guias.da(classe.codigo()), 1));
        juntar(origens, daRaca, doAntecedente, 1);
        return new CaracteristicasDoPersonagem(origens, Estado.NOVO, true);
    }

    /** A que ele usa, mesmo se quem criou apagou ou tirou da campanha. */
    @Override
    public Optional<Subclasse> subclasseDe(PersonagemDnd5e personagem, String classe) {
        String codigo = personagem.getSubclasse(classe);
        return codigo == null ? Optional.empty()
                : conteudos.emUso(TipoDeConteudo.SUBCLASSE, List.of(codigo)).stream().findFirst()
                        .map(c -> conteudos.paraRegra(c, Subclasse.class));
    }

    private List<Origem> origens(PersonagemDnd5e personagem) {
        List<Origem> origens = new ArrayList<>();
        for (NivelDeClasse c : personagem.getClasses()) {
            origens.add(Origem.de(guias.da(c.classe().codigo()), c.nivel()));
            subclasseDe(personagem, c.classe().codigo()).ifPresent(s -> origens.add(Origem.de(s, c.nivel())));
        }
        List<Caracteristica> talentos = conteudos.emUso(TipoDeConteudo.TALENTO, personagem.getTalentos()).stream()
                .sorted(Comparator.comparing(Conteudo::getNome))
                .map(c -> conteudos.paraRegra(c, Talento.class).caracteristica(c.getEfeitos())).toList();
        if (!talentos.isEmpty()) {
            origens.add(Origem.semClasse(CaracteristicasDoPersonagem.TALENTOS, talentos, personagem.getNivel()));
        }
        juntar(origens, origem.daRaca(personagem), origem.doAntecedente(personagem), personagem.getNivel());
        return origens;
    }

    private static void juntar(List<Origem> origens, Optional<Caracteristica> daRaca,
                               Optional<Caracteristica> doAntecedente, int nivel) {
        daRaca.ifPresent(c -> origens.add(Origem.semClasse(CaracteristicasDoPersonagem.RACA, List.of(c), nivel)));
        doAntecedente.ifPresent(c -> origens.add(
                Origem.semClasse(CaracteristicasDoPersonagem.ANTECEDENTE, List.of(c), nivel)));
    }

    private Estado estado(long personagemId) {
        Map<String, List<String>> porCaracteristica = new HashMap<>();
        for (EscolhaGuardada e : escolhas.findByChavePersonagemIdOrderByPosicaoAsc(personagemId)) {
            porCaracteristica.computeIfAbsent(e.getChave().caracteristica(), k -> new ArrayList<>()).add(e.getChave().opcao());
        }
        Map<String, Integer> gastos = new HashMap<>();
        Set<String> ativas = new HashSet<>();
        for (UsoGuardado uso : usos.findByChavePersonagemId(personagemId)) {
            if (uso.getGastos() > 0) {
                gastos.put(uso.getCaracteristica(), uso.getGastos());
            }
            if (uso.isAtiva()) {
                ativas.add(uso.getCaracteristica());
            }
        }
        return new Estado(porCaracteristica, gastos, ativas);
    }

    /** Deixa o banco igual ao estado novo: só cria, muda ou apaga o que for diferente. */
    public void guardar(PersonagemDnd5e personagem, CaracteristicasDoPersonagem novas) {
        long id = personagem.getId();
        Estado estado = novas.estado();

        Map<EscolhaGuardada.Chave, EscolhaGuardada> antigas = new HashMap<>();
        escolhas.findByChavePersonagemIdOrderByPosicaoAsc(id).forEach(e -> antigas.put(e.getChave(), e));
        estado.escolhas().forEach((caracteristica, opcoes) -> {
            for (int i = 0; i < opcoes.size(); i++) {
                EscolhaGuardada.Chave chave = new EscolhaGuardada.Chave(id, caracteristica, opcoes.get(i));
                EscolhaGuardada existente = antigas.remove(chave);
                if (existente == null) {
                    escolhas.save(new EscolhaGuardada(chave, i));
                } else {
                    existente.setPosicao(i);
                }
            }
        });
        escolhas.deleteAll(antigas.values());

        Map<String, UsoGuardado> usosAntigos = new HashMap<>();
        usos.findByChavePersonagemId(id).forEach(u -> usosAntigos.put(u.getCaracteristica(), u));
        Set<String> comLinha = new HashSet<>(estado.gastos().keySet());
        comLinha.addAll(estado.ativas());
        for (String chave : comLinha) {
            UsoGuardado uso = usosAntigos.remove(chave);
            if (uso == null) {
                uso = new UsoGuardado(new UsoGuardado.Chave(id, chave));
            }
            uso.mudar(estado.gastos().getOrDefault(chave, 0), estado.ativas().contains(chave));
            usos.save(uso);
        }
        usos.deleteAll(usosAntigos.values());
    }
}
