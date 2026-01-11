package org.ormi.priv.tfa.orderflow.kernel.product;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

/**
 * TODO: Complete Javadoc
 *
 * Identifiant typé pour un produit. Encapsule un {@link java.util.UUID}
 * et fournit une méthode utilitaire {@link #newId()} pour générer un nouveau
 * identifiant d'agrégat.
 */

public record ProductId(@NotNull UUID value) {
    public static ProductId newId() {
        return new ProductId(UUID.randomUUID());
    }
}
