package br.com.flyrpg;

import br.com.flyrpg.personagem.Personagem;
import jakarta.persistence.EntityManagerFactory;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import org.hibernate.LockMode;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.AbstractCollectionEvent;
import org.hibernate.event.spi.EventType;
import org.hibernate.event.spi.PostLoadEvent;
import org.hibernate.event.spi.PreCollectionUpdateEvent;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Vigia todos os testes da API: se algum código mudar um personagem que leu sem segurar, o teste falha.
 * É o que garante que uma tela nova não volte a gravar por cima do que outra pessoa fez.
 */
@TestConfiguration(proxyBeanMethods = false)
public class GuardaDoPersonagem {

    private static final Set<Object> LIDOS_SEM_SEGURAR =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    @Bean
    SmartInitializingSingleton vigiarPersonagens(EntityManagerFactory fabrica) {
        return () -> {
            EventListenerRegistry escutas = fabrica.unwrap(SessionFactoryImplementor.class).getServiceRegistry()
                    .getService(EventListenerRegistry.class);
            escutas.appendListeners(EventType.POST_LOAD, GuardaDoPersonagem::aoLer);
            escutas.appendListeners(EventType.PRE_UPDATE, evento -> {
                conferir(evento.getEntity());
                return false; // não veta a gravação
            });
            escutas.appendListeners(EventType.PRE_COLLECTION_UPDATE, (PreCollectionUpdateEvent evento) -> conferir(dono(evento)));
        };
    }

    private static void aoLer(PostLoadEvent evento) {
        if (evento.getEntity() instanceof Personagem personagem) {
            LockMode modo = evento.getSession().getPersistenceContext().getEntry(personagem).getLockMode();
            if (modo.lessThan(LockMode.PESSIMISTIC_WRITE)) {
                LIDOS_SEM_SEGURAR.add(personagem);
            }
        }
    }

    private static Object dono(AbstractCollectionEvent evento) {
        return evento.getAffectedOwnerOrNull();
    }

    private static void conferir(Object entidade) {
        if (entidade instanceof Personagem personagem && LIDOS_SEM_SEGURAR.contains(personagem)) {
            throw new IllegalStateException("O personagem " + personagem.getId() + " foi lido sem segurar e mudou depois: "
                    + "use PersonagemService.doDono ou paraMudar dentro de um @Transactional");
        }
    }
}
