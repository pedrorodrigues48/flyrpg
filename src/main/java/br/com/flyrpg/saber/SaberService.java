package br.com.flyrpg.saber;

import br.com.flyrpg.caracteristica.CaracteristicasGuardadas;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.SaberesDoPersonagem;
import br.com.flyrpg.regras.dnd5e.srd.Ferramentas;
import br.com.flyrpg.regras.dnd5e.srd.Idiomas;
import br.com.flyrpg.saber.dto.PedidoDeSaberes;
import br.com.flyrpg.saber.dto.SaberesDto;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Idiomas e ferramentas. Aprender mais que o da criação é permitido: acontece na história. */
@Service
public class SaberService {

    private final PersonagemService personagens;
    private final CaracteristicasGuardadas caracteristicas;

    public SaberService(PersonagemService personagens, CaracteristicasGuardadas caracteristicas) {
        this.personagens = personagens;
        this.caracteristicas = caracteristicas;
    }

    @Transactional(readOnly = true)
    public SaberesDto ver(long personagemId, long usuarioId) {
        return mostrar(personagens.doDono(personagemId, usuarioId));
    }

    @Transactional
    public SaberesDto escolher(long personagemId, long usuarioId, PedidoDeSaberes pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        List<String> erros = new ArrayList<>(SaberesDoPersonagem.erros(pedido.idiomas()));
        erros.addAll(SaberesDoPersonagem.erros(pedido.ferramentas()));
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros.stream().distinct().toList());
        }
        SaberesDoPersonagem novos = SaberesDoPersonagem.de(personagens.racaDe(personagem), personagens.antecedenteDe(personagem),
                personagem.getClasses(), limpos(pedido.idiomas()), limpos(pedido.ferramentas()));
        personagem.aprender(novos.idiomasEscolhidos(), novos.ferramentasEscolhidas());
        return mostrar(personagem);
    }

    private static Set<String> limpos(Set<String> escritos) {
        return escritos.stream().map(String::strip).collect(Collectors.toSet());
    }

    private SaberesDto mostrar(PersonagemDnd5e personagem) {
        SaberesDoPersonagem s = SaberesDoPersonagem.de(personagens.racaDe(personagem), personagens.antecedenteDe(personagem),
                personagem.getClasses(), personagem.getIdiomas(), personagem.getFerramentas());
        Ficha ficha = personagens.calcularFicha(personagem);
        boolean dobraAsDeLadrao = caracteristicas.de(personagem).especialistaComFerramentasDeLadrao();

        Function<String, String> nomeDaFerramenta =
                c -> Ferramentas.porCodigo(c).map(Ferramentas.Ferramenta::nome).orElse(c);
        return new SaberesDto(
                juntar(s.idiomasDados(), s.idiomasEscolhidos(), c -> Idiomas.todos().getOrDefault(c, c),
                        (codigo, saber) -> saber),
                s.idiomasFaltando(),
                Idiomas.todos().entrySet().stream().map(i -> new SaberesDto.Opcao(i.getKey(), i.getValue(), null, true)).toList(),
                juntar(s.ferramentasDadas(), s.ferramentasEscolhidas(), nomeDaFerramenta, (codigo, saber) -> {
                    boolean dobra = dobraAsDeLadrao && codigo.equals(CaracteristicasDoPersonagem.FERRAMENTAS_DE_LADRAO);
                    return new SaberesDto.Ferramenta(codigo, saber.nome(), saber.de(), dobra, testes(ficha, dobra));
                }),
                s.ferramentasFaltando(),
                Ferramentas.todas().stream().map(f -> new SaberesDto.Opcao(f.codigo(), f.nome(), f.grupo().nome(),
                        s.sugeridas().contains(f.codigo()))).toList());
    }

    private static Map<Atributo, Integer> testes(Ficha ficha, boolean especialista) {
        Map<Atributo, Integer> testes = new EnumMap<>(Atributo.class);
        for (Atributo a : Atributo.values()) {
            testes.put(a, SaberesDoPersonagem.bonusDoTeste(ficha, a, especialista));
        }
        return testes;
    }

    /** Primeiro o que veio pronto, depois o escolhido em ordem de nome. */
    private static <T> List<T> juntar(Map<String, String> dados, Set<String> escolhidos, Function<String, String> nome,
                                      BiFunction<String, SaberesDto.Saber, T> como) {
        List<SaberesDto.Saber> todos = new ArrayList<>();
        dados.forEach((codigo, de) -> todos.add(new SaberesDto.Saber(codigo, nome.apply(codigo), de)));
        escolhidos.stream().map(c -> new SaberesDto.Saber(c, nome.apply(c), null))
                .sorted(java.util.Comparator.comparing(SaberesDto.Saber::nome)).forEach(todos::add);
        return todos.stream().map(t -> como.apply(t.codigo(), t)).toList();
    }
}
