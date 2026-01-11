package org.ormi.priv.tfa.orderflow.cqrs.infra.jpa;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import org.ormi.priv.tfa.orderflow.cqrs.infra.persistence.OutboxRepository;

import io.quarkus.arc.DefaultBean;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/**
 * TODO: Complete Javadoc
 *
 * Implémentation JPA du référentiel Outbox utilisant Panache. Fournit les
 * opérations de base (publish, fetch, delete, markFailed) pour gérer les
 * entrées outbox et les rejouer en batchs avec retry.
 */

@ApplicationScoped
@DefaultBean
public class JpaOutboxRepository implements PanacheRepository<OutboxEntity>, OutboxRepository {
	private static final int DEFAULT_DELAY_MS = 5000;
	private static final String SQL_FETCH_QUERY = loadSQLQueryFromFile("/db/queries/findReadyByAggregateTypeOrderByAggregateVersion.sql");

	@Override
	public void publish(OutboxEntity entity) {
		persist(entity);
	}

	    @Override
	    @SuppressWarnings("unchecked")
	    public List<OutboxEntity> fetchReadyByAggregateTypeOrderByAggregateVersion(final String aggregateType, final int limit,
		    final int maxRetries) {
		return (List<OutboxEntity>) getEntityManager()
				.createNativeQuery(SQL_FETCH_QUERY, OutboxEntity.class)
				.setParameter("aggregateTypes", aggregateType)
				.setParameter("maxAttempts", maxRetries)
				.setMaxResults(limit)
				.getResultList();
	}

	@Transactional
	@Override
	public void delete(final OutboxEntity entity) {
		deleteById(entity.getId());
	}

	@Override
	public void markFailed(final OutboxEntity entity, final String err) {
		markFailed(entity, err, DEFAULT_DELAY_MS);
	}

	@Transactional
	@Override
	public void markFailed(final OutboxEntity entity, final String err, final int delayMs) {
		update("lastError = ?1, nextAttemptAt = ?2, attempts = attempts + 1 WHERE id = ?3",
				err, Instant.now().plusMillis(delayMs), entity.getId());
	}

	private static String loadSQLQueryFromFile(final String classpath) {
		try (InputStream is = JpaOutboxRepository.class.getResourceAsStream(classpath)) {
			return new String(is.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
