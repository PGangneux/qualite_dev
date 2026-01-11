package org.ormi.priv.tfa.orderflow.cqrs.infra.persistence;

import java.util.List;

import org.ormi.priv.tfa.orderflow.cqrs.infra.jpa.OutboxEntity;

/**
 * TODO: Complete Javadoc
 *
 * Contrat de persistance pour l'Outbox. Définit les opérations de base
 * pour publier, récupérer, supprimer et marquer comme échoué les entrées
 * de l'outbox utilisées par le Transactional Outbox pattern.
 */

public interface OutboxRepository {
    void publish(OutboxEntity entity);
    List<OutboxEntity> fetchReadyByAggregateTypeOrderByAggregateVersion(String aggregateType, int limit, int maxRetries);
    void delete(OutboxEntity entity);
    void markFailed(OutboxEntity entity, String err);
    void markFailed(OutboxEntity entity, String err, int retryAfter);
}
