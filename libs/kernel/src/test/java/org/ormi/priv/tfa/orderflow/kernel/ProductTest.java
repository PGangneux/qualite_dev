package org.ormi.priv.tfa.orderflow.kernel;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.ormi.priv.tfa.orderflow.cqrs.EventEnvelope;
import org.ormi.priv.tfa.orderflow.kernel.product.ProductEventV1.ProductDescriptionUpdated;
import org.ormi.priv.tfa.orderflow.kernel.product.ProductEventV1.ProductNameUpdated;
import org.ormi.priv.tfa.orderflow.kernel.product.ProductEventV1.ProductRetired;
import org.ormi.priv.tfa.orderflow.kernel.product.ProductId;
import org.ormi.priv.tfa.orderflow.kernel.product.ProductLifecycle;
import org.ormi.priv.tfa.orderflow.kernel.product.SkuId;

@DisplayName("ProductTest - Tests unitaires pour l'agrégat Product")
class ProductTest {

    private SkuId validSkuId;

    @BeforeEach
    void setUp() {
        validSkuId = SkuId.of("SKU-001");
    }

    @Nested
    @DisplayName("Méthode create")
    class CreateTests {

        @Nested
        @DisplayName("Cas valide")
        class ValidCases {

            @Test
            @DisplayName("Création d'un produit valide doit retourner un produit")
            void testCreateValidProduct_ReturnsProduct() {
                // Given
                String name = "Laptop";
                String description = "A powerful laptop";

                // When
                Product product = Product.create(name, description, validSkuId);

                // Then
                assertNotNull(product, "Le produit ne doit pas être null");
                assertEquals(name, product.getName());
                assertEquals(description, product.getDescription());
                assertEquals(validSkuId, product.getSkuId());
            }

            @Test
            @DisplayName("Création d'un produit valide ne doit pas jeter d'exception")
            void testCreateValidProduct_NoException() {
                // When/Then
                assertDoesNotThrow(() -> Product.create("Laptop", "A powerful laptop", validSkuId));
            }

            @Test
            @DisplayName("Produit créé doit être à l'état ACTIVE")
            void testCreateValidProduct_StateIsActive() {
                // When
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // Then
                assertEquals(ProductLifecycle.ACTIVE, product.getStatus());
            }

            @Test
            @DisplayName("Produit créé doit avoir une version initiale de 1")
            void testCreateValidProduct_InitialVersion() {
                // When
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // Then
                assertEquals(1L, product.getVersion());
            }

            @Test
            @DisplayName("Produit créé doit avoir un ProductId unique")
            void testCreateValidProduct_UniqueId() {
                // When
                Product product1 = Product.create("Laptop", "A powerful laptop", validSkuId);
                Product product2 = Product.create("Laptop", "A powerful laptop", validSkuId);

                // Then
                assertNotEquals(product1.getId(), product2.getId());
            }
        }

        @Nested
        @DisplayName("Cas invalides")
        class InvalidCases {

            @Test
            @DisplayName("Création avec nom null doit jeter une exception")
            void testCreateWithNullName_ThrowsException() {
                // When/Then
                assertThrows(ConstraintViolationException.class,
                        () -> Product.create(null, "Description", validSkuId));
            }

            @Test
            @DisplayName("Création avec nom vide doit jeter une exception")
            void testCreateWithEmptyName_ThrowsException() {
                // When/Then
                assertThrows(ConstraintViolationException.class,
                        () -> Product.create("", "Description", validSkuId));
            }

            @Test
            @DisplayName("Création avec description null doit jeter une exception")
            void testCreateWithNullDescription_ThrowsException() {
                // When/Then
                assertThrows(ConstraintViolationException.class,
                        () -> Product.create("Laptop", null, validSkuId));
            }

            @Test
            @DisplayName("Création avec skuId null doit jeter une exception")
            void testCreateWithNullSkuId_ThrowsException() {
                // When/Then
                assertThrows(ConstraintViolationException.class,
                        () -> Product.create("Laptop", "Description", null));
            }
        }
    }

    @Nested
    @DisplayName("Méthode updateName")
    class UpdateNameTests {

        @Nested
        @DisplayName("Mise à jour valide")
        class ValidUpdateName {

            @Test
            @DisplayName("Mise à jour du nom d'un produit actif ne doit pas jeter d'exception")
            void testUpdateNameOnActiveProduct_NoException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When/Then
                assertDoesNotThrow(() -> product.updateName("Desktop"));
            }

            @Test
            @DisplayName("Mise à jour du nom doit modifier la valeur")
            void testUpdateNameOnActiveProduct_UpdatesName() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                String newName = "Desktop";

                // When
                EventEnvelope<ProductNameUpdated> envelope = product.updateName(newName);

                // Then
                assertEquals(newName, product.getName());
                assertNotNull(envelope);
            }

            @Test
            @DisplayName("Mise à jour du nom doit incrémenter la version")
            void testUpdateNameOnActiveProduct_IncrementsVersion() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                Long initialVersion = product.getVersion();

                // When
                product.updateName("Desktop");

                // Then
                assertEquals(initialVersion + 1, product.getVersion());
            }

            @Test
            @DisplayName("Mise à jour du nom doit retourner un EventEnvelope avec ProductNameUpdated")
            void testUpdateNameOnActiveProduct_ReturnsCorrectEvent() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When
                EventEnvelope<ProductNameUpdated> envelope = product.updateName("Desktop");

                // Then
                assertNotNull(envelope);
                assertNotNull(envelope.event());
                assertEquals(ProductNameUpdated.class, envelope.event().getClass());
            }
        }

        @Nested
        @DisplayName("Mise à jour invalide")
        class InvalidUpdateName {

            @Test
            @DisplayName("Mise à jour du nom d'un produit retiré doit jeter une exception")
            void testUpdateNameOnRetiredProduct_ThrowsException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                product.retire();

                // When/Then
                assertThrows(IllegalStateException.class, () -> product.updateName("Desktop"));
            }

            @Test
            @DisplayName("Mise à jour du nom avec valeur null doit jeter une exception")
            void testUpdateNameWithNullValue_ThrowsException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When/Then
                assertThrows(ConstraintViolationException.class, () -> product.updateName(null));
            }

            @Test
            @DisplayName("Mise à jour du nom avec valeur vide doit jeter une exception")
            void testUpdateNameWithEmptyValue_ThrowsException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When/Then
                assertThrows(ConstraintViolationException.class, () -> product.updateName(""));
            }
        }
    }

    @Nested
    @DisplayName("Méthode updateDescription")
    class UpdateDescriptionTests {

        @Nested
        @DisplayName("Mise à jour valide")
        class ValidUpdateDescription {

            @Test
            @DisplayName("Mise à jour de la description d'un produit actif ne doit pas jeter d'exception")
            void testUpdateDescriptionOnActiveProduct_NoException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When/Then
                assertDoesNotThrow(() -> product.updateDescription("A new description"));
            }

            @Test
            @DisplayName("Mise à jour de la description doit modifier la valeur")
            void testUpdateDescriptionOnActiveProduct_UpdatesDescription() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                String newDescription = "An updated description";

                // When
                EventEnvelope<ProductDescriptionUpdated> envelope = product.updateDescription(newDescription);

                // Then
                assertEquals(newDescription, product.getDescription());
                assertNotNull(envelope);
            }

            @Test
            @DisplayName("Mise à jour de la description doit incrémenter la version")
            void testUpdateDescriptionOnActiveProduct_IncrementsVersion() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                Long initialVersion = product.getVersion();

                // When
                product.updateDescription("An updated description");

                // Then
                assertEquals(initialVersion + 1, product.getVersion());
            }

            @Test
            @DisplayName("Mise à jour de la description doit retourner un EventEnvelope avec ProductDescriptionUpdated")
            void testUpdateDescriptionOnActiveProduct_ReturnsCorrectEvent() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When
                EventEnvelope<ProductDescriptionUpdated> envelope = product.updateDescription("New description");

                // Then
                assertNotNull(envelope);
                assertNotNull(envelope.event());
                assertEquals(ProductDescriptionUpdated.class, envelope.event().getClass());
            }
        }

        @Nested
        @DisplayName("Mise à jour invalide")
        class InvalidUpdateDescription {

            @Test
            @DisplayName("Mise à jour de la description d'un produit retiré doit jeter une exception")
            void testUpdateDescriptionOnRetiredProduct_ThrowsException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                product.retire();

                // When/Then
                assertThrows(IllegalStateException.class, () -> product.updateDescription("New description"));
            }

            @Test
            @DisplayName("Mise à jour de la description avec valeur null doit jeter une exception")
            void testUpdateDescriptionWithNullValue_ThrowsException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When/Then
                assertThrows(NullPointerException.class, () -> product.updateDescription(null));
            }
        }
    }

    @Nested
    @DisplayName("Méthode retire")
    class RetireTests {

        @Nested
        @DisplayName("Retraite valide")
        class ValidRetire {

            @Test
            @DisplayName("Retraite d'un produit actif ne doit pas jeter d'exception")
            void testRetireActiveProduct_NoException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When/Then
                assertDoesNotThrow(product::retire);
            }

            @Test
            @DisplayName("Retraite d'un produit actif doit changer le statut à RETIRED")
            void testRetireActiveProduct_ChangesStatusToRetired() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When
                product.retire();

                // Then
                assertEquals(ProductLifecycle.RETIRED, product.getStatus());
            }

            @Test
            @DisplayName("Retraite d'un produit doit incrémenter la version")
            void testRetireActiveProduct_IncrementsVersion() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                Long initialVersion = product.getVersion();

                // When
                product.retire();

                // Then
                assertEquals(initialVersion + 1, product.getVersion());
            }

            @Test
            @DisplayName("Retraite d'un produit doit retourner un EventEnvelope avec ProductRetired")
            void testRetireActiveProduct_ReturnsCorrectEvent() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);

                // When
                EventEnvelope<ProductRetired> envelope = product.retire();

                // Then
                assertNotNull(envelope);
                assertNotNull(envelope.event());
                assertEquals(ProductRetired.class, envelope.event().getClass());
            }
        }

        @Nested
        @DisplayName("Retraite invalide")
        class InvalidRetire {

            @Test
            @DisplayName("Retraite d'un produit déjà retiré doit jeter une exception")
            void testRetireRetiredProduct_ThrowsException() {
                // Given
                Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
                product.retire();

                // When/Then
                assertThrows(IllegalStateException.class, product::retire);
            }
        }
    }

    @Nested
    @DisplayName("Contraintes métier")
    class BusinessConstraints {

        @Test
        @DisplayName("Un produit retiré ne doit pas pouvoir être mis à jour (nom)")
        void testRetiredProductCannotUpdateName() {
            // Given
            Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
            product.retire();

            // When/Then
            assertThrows(IllegalStateException.class, () -> product.updateName("Desktop"));
        }

        @Test
        @DisplayName("Un produit retiré ne doit pas pouvoir être mis à jour (description)")
        void testRetiredProductCannotUpdateDescription() {
            // Given
            Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
            product.retire();

            // When/Then
            assertThrows(IllegalStateException.class, () -> product.updateDescription("New description"));
        }

        @Test
        @DisplayName("Plusieurs mises à jour doivent incrémenter correctement la version")
        void testMultipleUpdatesIncrementVersionCorrectly() {
            // Given
            Product product = Product.create("Laptop", "A powerful laptop", validSkuId);
            assertEquals(1L, product.getVersion());

            // When
            product.updateName("Desktop");
            assertEquals(2L, product.getVersion());

            product.updateDescription("A new description");
            assertEquals(3L, product.getVersion());

            // Then
            product.retire();
            assertEquals(4L, product.getVersion());
        }
    }
}
