package org.ormi.priv.tfa.orderflow.cqrs;

import java.time.Instant;
import java.util.UUID;

/**
 * TODO: Complete Javadoc
 *
 * Wrapper léger d'un événement de domaine fournissant le type d'agrégat,
 * l'identifiant d'agrégat, la séquence (version) et un horodatage.
 * Utilisé par l'infrastructure CQRS pour append/traiter des événements de façon
 * homogène.
 *
 * @param <E> le type de l'événement métier
 */

public class EventEnvelope<E extends DomainEvent> {
    private final E event;
    private final Long sequence;
    private final Instant timestamp;

    public EventEnvelope(final E event, final Long sequence, final Instant timestamp) {
        this.event = event;
        this.sequence = sequence;
        this.timestamp = timestamp;
    }

    public UUID aggregateId() {
        return event.aggregateId();
    }
    public String aggregateType() {
        return event.aggregateType();
    }
    public E event() {
        return event;
    }
    public Long sequence() {
        return sequence;
    }
    public Instant timestamp() {
        return timestamp;
    }

    public static <E extends DomainEvent> EventEnvelope<E> with(final E event, final Long sequence) {
        return new EventEnvelope<>(event, sequence, Instant.now());
    }
}
