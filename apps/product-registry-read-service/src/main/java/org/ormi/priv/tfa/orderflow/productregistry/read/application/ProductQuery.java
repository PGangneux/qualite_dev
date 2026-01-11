package org.ormi.priv.tfa.orderflow.productregistry.read.application;

import org.ormi.priv.tfa.orderflow.kernel.product.ProductId;

/**
 * TODO: Complete Javadoc
 *
 * Représente les différentes requêtes (queries) supportées par le service
 * de lecture pour les produits (récupération par id, pagination, recherche
 * par motif SKU). Ces objets servent de messages internes pour orchester
 * l'accès aux projections.
 */

public sealed interface ProductQuery {
    public record GetProductByIdQuery(ProductId productId) implements ProductQuery {
    }

    public record ListProductQuery(int page, int size) implements ProductQuery {
    }

    public record ListProductBySkuIdPatternQuery(String skuIdPattern, int page, int size) implements ProductQuery {
    }
}
