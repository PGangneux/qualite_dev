package org.ormi.priv.tfa.orderflow.contracts.productregistry.v1.read;

import java.time.Instant;

/**
 * TODO: Complete Javadoc
 *
 * DTO contractuel représentant un élément de flux pour le streaming SSE/Realtime.
 * Transporte le type d'événement, l'identifiant du produit et l'horodatage.
 */

public record ProductStreamElementDto(
    String type,
    String productId,
    Instant occuredAt
) {
}
