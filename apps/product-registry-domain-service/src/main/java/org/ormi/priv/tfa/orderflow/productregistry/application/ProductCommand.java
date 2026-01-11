package org.ormi.priv.tfa.orderflow.productregistry.application;

import org.ormi.priv.tfa.orderflow.kernel.product.ProductId;
import org.ormi.priv.tfa.orderflow.kernel.product.SkuId;

/**
 * TODO: Complete Javadoc
 *
 * Représente les commandes (Command) du domaine produit. Chaque {@code record}
 * correspond à une intention mutative (enregistrer, retirer, modifier le nom
 * ou la description). Ces objets sont envoyés aux services applicatifs qui
 * effectuent les modifications et publient les événements.
 */

public sealed interface ProductCommand {
    public record RegisterProductCommand(
            String name,
            String description,
            SkuId skuId) implements ProductCommand {
    }

    public record RetireProductCommand(ProductId productId) implements ProductCommand {
    }

    public record UpdateProductNameCommand(ProductId productId, String newName) implements ProductCommand {
    }

    public record UpdateProductDescriptionCommand(ProductId productId, String newDescription) implements ProductCommand {
    }
}
