package br.com.flyrpg.op;

import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.op.Agente;
import br.com.flyrpg.regras.op.Nex;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Recursos;
import br.com.flyrpg.sistema.SistemaDeRpg;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** O OP respondendo ao portal. */
@Component
public class OpNoPortal implements SistemaDeRpg {

    private final AgenteService agentes;
    private final Estante estante;

    public OpNoPortal(AgenteService agentes, Estante estante) {
        this.agentes = agentes;
        this.estante = estante;
    }

    @Override
    public Sistema sistema() {
        return Sistema.OP;
    }

    @Override
    public Resumo resumo(Personagem personagem) {
        PersonagemOp p = PersonagemOp.de(personagem);
        Agente agente = p.getFicha();
        return new Resumo(estante.emUso(p).origem(agente.origem()).map(OrigemDoAgente::nome).orElse(null),
                agente.classe().nome(), agente.classe().name(), Nex.porcento(agente.passo()));
    }

    @Override
    public Vida vida(Personagem personagem) {
        PersonagemOp p = PersonagemOp.de(personagem);
        Recursos r = p.getFicha().recursos();
        int maximo = agentes.calcular(p).maximos().pv();
        return new Vida(r.pv(), maximo, r.pvTemporarios(), FaixaDePv.de(r.pv(), maximo, r.morte().perdido()));
    }

    @Override
    public int defesa(Personagem personagem) {
        return agentes.calcular(PersonagemOp.de(personagem)).defesa();
    }

    @Override
    public int iniciativa(Personagem personagem) {
        return agentes.calcular(PersonagemOp.de(personagem)).pericia(Pericia.INICIATIVA).teste().bonus();
    }

    /** As marcadas, com morrendo e enlouquecendo, que vêm sozinhas, na frente. */
    @Override
    public List<CondicaoMarcada> condicoes(Personagem personagem) {
        Agente agente = PersonagemOp.de(personagem).getFicha();
        List<CondicaoMarcada> lista = new ArrayList<>();
        if (agente.recursos().morte().ativa()) {
            lista.add(new CondicaoMarcada(null, "Morrendo"));
        }
        if (agente.recursos().loucura().ativa()) {
            lista.add(new CondicaoMarcada(null, "Enlouquecendo"));
        }
        agente.condicoes().stream().sorted().forEach(c -> lista.add(new CondicaoMarcada(c.name(), c.nome())));
        return lista;
    }
}
