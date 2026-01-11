package org.ormi.priv.tfa.orderflow.kernel.product.persistence;

import org.ormi.priv.tfa.orderflow.kernel.product.ProductEventV1;

/**
 * TODO: Complete Javadoc
 *
 * Énumération des versions d'événements produit supportées. Actuellement,
 * seule la version V1 est implémentée et doit être utilisée pour le mapping
 * vers les enveloppes et projections.
 */

public enum ProductEventVersion {
    V1(ProductEventV1.EVENT_VERSION);

    private final int value;

    ProductEventVersion(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
