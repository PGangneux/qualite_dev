package org.ormi.priv.tfa.orderflow.cqrs.infra.persistence;

import org.ormi.priv.tfa.orderflow.cqrs.EventEnvelope;
import org.ormi.priv.tfa.orderflow.cqrs.infra.jpa.EventLogEntity;

/**
 * TODO: Complete Javadoc
 *
 * Contrat de persistance pour l'Event Log. Définit l'opération d'append
 * permettant d'enregistrer immuablement des enveloppes d'événements.
 */

public interface EventLogRepository {
    EventLogEntity append(EventEnvelope<?> eventLog);
}
