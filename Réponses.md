# TP Exercice 1 - Analyser l'application

## Tâche 1 : Ségrégation des responsabilités

### 1. Quels sont les principaux domaines métiers de l'application Order flow ?

| Domaine métier | Rôle principal dans l'application Order Flow |
|----------------|---------------------------------------------|
| OrderProcessingContext | Gère le traitement des commandes : validation, paiement, expédition. |
| CartManagementContext | Gère les paniers d’achat : ajout, suppression, mise à jour des articles. |
| StockManagementContext | Assure la gestion des stocks : disponibilité, réservations, ajustements. |
| ProductCatalogManagementContext | Gère le catalogue produit : descriptions, prix, catégories. |
| ProductRegistryManagementContext | Référentiel des produits : identifiants, métadonnées, relations. |
| CustomerManagementContext | Gère les informations clients : profils, adresses, préférences. |
| MoneyContext | Gère les aspects monétaires : devises, prix, taxes, conversions. |
| EventSourcingContext | Fournit une infrastructure pour la traçabilité des événements métiers. |
| Shared Kernel | Contient les éléments partagés entre plusieurs contextes (ex. : types communs, règles de validation). |

### 2. Comment les services sont-ils conçus pour implémenter les domaines métiers ?

les services utilisent les bibliothèques de libs pour implémenter les domaines métiers,
et il y a une séparation des services : `product-registry-domain-service` et `product-registry-read-service` pour la logique métier pure, 
et `store-front`/`store-back` pour les services de présentation/accès.

### 3. Quelles sont les responsabilités des modules :

**Modules applicatifs (apps)**

- **apps/store-back**
  - **Rôle** : back‑end du magasin.
  - **Responsabilités** :
    - Exposer des APIs pour la gestion des commandes, clients, paiements.
    - Consommer les contrats du registre produit (`contracts:product-registry-contract`) pour interagir avec le domaine produit.
    - Servir de couche métier côté "store" (logique d’achat, panier, etc.).

- **apps/store-front**
  - **Rôle** : front‑end ou API orientée vers l’expérience utilisateur.
  - **Responsabilités** :
    - Fournir l’interface (web/mobile) pour les clients.
    - Orchestrer les appels vers `store-back`.
    - Gérer la présentation et l’expérience utilisateur.

- **apps/product-registry-domain-service**
  - **Rôle** : service de domaine métier produit.
  - **Responsabilités** :
    - Implémenter les règles métier du registre produit (création, modification, validation).
    - Utiliser `kernel` pour les abstractions de base et `cqrs-support` pour séparer commandes et requêtes.
    - Publier des événements/contrats (`contracts:product-registry-contract`) pour les autres services.

- **apps/product-registry-read-service**
  - **Rôle** : service de lecture optimisée du registre produit.
  - **Responsabilités** :
    - Fournir des vues matérialisées ou des projections pour la consultation rapide des produits.
    - Utiliser `cqrs-support` pour implémenter la partie "Query" du CQRS.
    - Exposer des APIs de lecture aux autres services (comme `store-back`).

**Modules bibliothèques (libs)**

- **libs/kernel**
  - **Rôle** : noyau technique partagé.
  - **Responsabilités** :
    - Fournir des abstractions de base (entités, agrégats, value objects, événements).
    - Supporter le DDD (Domain Driven Design).

- **libs/bom-platform**
  - **Rôle** : gestion des dépendances.
  - **Responsabilités** :
    - Centraliser les versions des dépendances.
    - Garantir la cohérence des versions entre tous les modules.

- **libs/cqrs-support**
  - **Rôle** : support du pattern CQRS.
  - **Responsabilités** :
    - Fournir des classes et outils pour gérer les CommandHandlers et QueryHandlers.
    - Faciliter la séparation lecture/écriture dans les services.

- **libs/sql**
  - **Rôle** : persistance SQL.
  - **Responsabilités** :
    - Fournir des utilitaires pour interagir avec des bases relationnelles.
    - Gérer les repositories, migrations, et mapping.
    - Abstraire l’accès aux données.

## Tâche 2 : Identifier les concepts principaux

### 1. Quels sont les concepts principaux utilisés dans l'application Order flow ?

**Stockage des données**
Les données sont stockées dans une base relationnelle SQL, avec des schémas gérés par Liquibase.

**Gestion des transactions**
Les transactions sont gérées au niveau du service de domaine (par exemple `store-back` ou `product-registry-domain-service`).
Chaque CommandHandler exécute une logique métier dans une transaction unique :
- Validation des règles métier.
- Écriture en base.
- Publication d’événements en sortie.
Cela garantit que soit tout est appliqué, soit rien n’est écrit.

**Gestion des événements métier**
Pattern utilisé : Outbox + Event Log (défini dans `platform/main-changelog.xml`).
Lorsqu’une commande est validée, un événement est écrit dans l’outbox.
Un processus asynchrone publie ensuite l’événement vers les autres services.
Les événements sont décrits dans `libs/contracts` (DTOs, messages partagés).
Cela permet une communication asynchrone et découplée entre microservices.

**Gestion des erreurs**
- **Erreurs métier** : gérées dans les CommandHandlers par des exceptions spécifiques (ex. "stock insuffisant").
Elles sont propagées vers l’API (`store-back`) pour informer le client.
- **Erreurs techniques** : gérées par des mécanismes de retry et de logs.
Exemple : si la publication d’un événement échoue, il reste dans l’outbox et sera rejoué.
Cela permet de distinguer clairement les règles métier des problèmes techniques.

**Formes des échanges entre services**
- **Synchrone (API REST/HTTP)** :
Utilisé pour les appels directs (ex. `store-front` → `store-back`).
- **Asynchrone (Events)** :
Utilisé pour propager les changements métier (ex. "OrderCreated", "ProductReserved").
Implémenté via l’outbox.

### 2. Comment les concepts principaux sont-ils implémentés dans les différents modules ?

- **Espaces de noms** : Packages Java suivent DDD (`org.ormi.priv.tfa.orderflow.[domaine]`).
- **DDD** : Modèles dans `kernel`, orchestrés dans `apps`.
- **CQRS** : Séparation commande/lecture via `cqrs-support`.
- **Event Sourcing/Outbox** : Tables SQL, interactions via JPA.
- **Contrats** : DTOs dans `contracts`.
- **Frameworks** : Quarkus (backend), Angular (frontend).
- **Générique vs Spécifique** : Patterns factorisés dans `libs`, logique métier spécifique dans `apps`.
- **Dépendances** : Centralisées via BOM (`bom-platform`), communication via REST/DTOs/événements.

### 3. Que fait la bibliothèque libs/cqrs-support ? Comment est-elle utilisée dans les autres modules (relation entre métier et structure du code) ?

La bibliothèque `cqrs-support` fournit l'infrastructure technique pour implémenter le pattern CQRS et l'architecture Event Sourcing. Elle expose les abstractions et utilitaires centraux pour :

- Événements de domaine (`DomainEvent`)
- Enveloppes d'événements (`EventEnvelope`)
- Projections (`Projector`)
- Persistance (Event Store et Outbox Pattern)

### 4. Que fait la bibliothèque libs/bom-platform ?

Centralisée des dépendances. Elle unifie les versions de toutes les bibliothèques utilisées.

### 5. Comment l'implémentation actuelle du CQRS et du Kernel assure-t-elle la fiabilité des états internes de l'application ?

Fiabilité garantie par plusieurs couches : le Kernel valide et empêche les états invalides, les opérations d’écriture sont atomiques en sauvegardant l’état métier, l’EventLog et l’Outbox dans la même transaction, 
et les projections appliquent des contrôles de version/idempotence ; l’Outbox + retries assure la publication fiable des événements.

# TP Exercice 2 - Tests et architecture

## Tâche 5 : Questions

### 1. Quelle est la différence entre les tests unitaires et les tests d'intégration ?

Les tests unitaires testent une unité isolée du code (généralement une méthode ou une classe) sans dépendances externes. Leur objectif est de vérifier la logique de l'unité de code.

Les tests d'intégration, en revanche, testent l'interaction entre plusieurs unités ou composants, souvent en incluant des dépendances réelles (comme des bases de données ou des services externes). 
Ils vérifient que les différentes parties du système fonctionnent correctement ensemble.

### 2. Est-il pertinent de systématiquement couvrir 100% de la base de code par des tests ? Expliquer votre réponse.

Non, il n'est pas toujours pertinent de viser une couverture de 100%. Elle peut être coûteuse en temps et en effort pour des parties du code peu critiques (comme les getters/setters ou le code généré). 
Il est préférable de se concentrer sur la logique métier complexe.

### 3. Quels avantages apporte une architecture en couches d'oignon dans la couverture des tests ? Expliquer votre réponse en prenant pour exemple ce que vous avez pu observer sur l'écriture des tests de la tâche 3.

- **Tests unitaires faciles** : Chaque couche peut être testée indépendamment avec des mocks pour les couches externes.
- **Réduction des dépendances** : Pas besoin de bases de données ou de services externes pour tester la logique métier.
- **Maintenance simplifiée** : Les changements dans une couche n'affectent pas les tests des autres.

### 4. Expliquer la nomenclature des packages infra, application, jpa, web, client, model.

Le package **model** contient le cœur métier de l’application. On y trouve les entités, les value objects, les événements et toutes les règles métier. Ce code décrit le fonctionnement du domaine et empêche les états invalides, sans dépandances.

Le package **application** contient la logique applicative. Il orchestre les cas d’usage en appelant le modèle métier, en enchaînant les actions et en gérant les transactions. Il ne contient pas de logique technique et ne sait pas comment les données sont stockées ou exposées.

Le package **infra** regroupe toute l’infrastructure technique. Il contient les implémentations concrètes nécessaires au fonctionnement de l’application, comme l’accès aux bases de données, la configuration, la messagerie ou l’intégration avec des systèmes externes.

Le package **jpa** est dédié à la persistance relationnelle. Il contient les entités JPA et les mappings vers la base de données. Il traduit le modèle métier vers un format compatible avec la base, sans polluer le domaine avec des contraintes techniques.

Le package **web** correspond à la couche d’entrée HTTP. Il gère les requêtes et réponses REST, la sérialisation JSON et la validation des données entrantes. Il transforme les appels HTTP en commandes ou requêtes applicatives, sans contenir de logique métier.

Le package **client** contient les composants qui permettent d’appeler des services externes. Il encapsule les appels à des APIs, à des brokers de messages ou à des systèmes tiers afin d’isoler le reste de l’application de ces dépendances.


# TP Exercice 4 — Projection des événements dans des vues matérialisées


## Tâche 1 :  Questions sur la base de code 

### 1. Expliquer le rôle de l'interface Projector dans le système de gestion des événements.

Définit le contrat pour projeter des événements (`EventEnvelope`) sur un état `S` (vue matérialisée). Elle permet de transformer des événements de domaine en états de lecture 
et fournit des méthodes pour appliquer un événement ou une séquence d'événements en respectant l'ordre et les versions.

### 2. Expliquer le rôle du type S dans l'interface Projector.

Représente le type de l'état projeté (la vue matérialisée). Ex. dans cette base, `S` = `ProductView` pour `ProductViewProjector`.


### 4. Quel est l'intérêt de passer par une interface Projector plutôt que d'utiliser une classe concrète ?

Passer par une interface Projector permet d’abord de séparer le contrat de l’implémentation. 
L’interface définit ce que doit faire un projector, c’est-à-dire projeter un événement vers une vue de lecture, sans dire comment c’est fait. 
Le reste de l’application dépend donc d’un comportement attendu, et non d’une classe concrète.
Cela facilite la testabilité (on peut mocker l’interface), l’injection de dépendances (on peut changer l’implémentation sans modifier le code qui l’utilise),
et l’extensibilité (on peut ajouter de nouveaux projecteurs sans toucher au code existant).

### 5. Quel est le rôle de la classe ProjectionResult dans l'interface Projector ?

Rôle de `ProjectionResult` : monade encapsulant le résultat d'une projection — succès (avec l'état projeté), échec (avec message d'erreur) ou no-op (aucun changement). Permet de composer les projections avec `map`/`flatMap` et d'éviter l'usage systématique d'exceptions.

### 6. Expliquer en quoi l'usage de la Monade est intéressant par rapport à la méthode de gestion d'erreur traditionnelle en Java et détailler les avantages concrets.

L'usage de la Monade (comme `ProjectionResult`) permet une gestion d'erreur fonctionnelle et déclarative, contrairement à la gestion traditionnelle avec exceptions qui est impérative et coûteuse.

Avantages :
- **Composition déclarative** : Les erreurs se propagent automatiquement via `map`/`flatMap`, évitant les try-catch imbriqués.
- **Immuabilité et testabilité** : Résultats immuables, faciles à tester.
- **Lisibilité** : Code plus fluide.

## Tâche 2 — Outboxing

### 1. Expliquer le rôle de l'interface OutboxRepository dans le système de gestion des événements.

L'interface `OutboxRepository` sert de contrat de persistance pour la table `eventing.outbox`. 
Elle définit les opérations essentielles telles que publier un événement (`publish`), 
récupérer les entrées prêtes triées par version (`fetchReadyByAggregateTypeOrderByAggregateVersion`), 
supprimer une entrée après succès (`delete`), 
et marquer une entrée en échec pour retry (`markFailed`).

### 2. Expliquer comment l'Outbox Pattern permet de garantir la livraison des événements dans un système distribué.

L'Outbox Pattern garantit la livraison fiable des événements dans un système distribué en écrivant l'événement ou sa référence dans une table locale au sein de la même transaction que la persistance métier. 
Un poller externe lit ensuite l'outbox et publie les événements de manière asynchrone, assurant ainsi l'atomicité entre la persistance des données métier et la publication des événements, évitant les pertes ou duplications.

### 3. En analysant le code existant, décrire le fonctionnement de l'Outbox Pattern concrètement dans le contexte de l'application. Créez un diagramme pour illustrer le flux des événements. Créez un diagramme de séquence pour montrer le séquencement des interactions entre les différents composants. Précisez les intéractions transactionnelles.

**Diagramme de flux des événements :**

![Flux des événements](flux.png)

**Diagramme de séquence :**

![séquance](sequence.png)

Les interactions transactionnelles se limitent à une seule transaction pour l'écriture (persist + event log + outbox), suivie d'une publication asynchrone via le poller (qui utilise `@Transactional` pour chaque traitement de message).

### 4. Expliquer comment l'Outbox Pattern peut être utilisé pour gérer les erreurs de livraison des événements dans cette base de code. Référez-vous ici au schéma de données dans les fichiers XML liquibase et aux implémentations concrètes.

L'Outbox Pattern gère les erreurs de livraison des événements en utilisant des mécanismes de retry basés sur les colonnes `attempts` et `next_attempt_at` dans la table `outbox`. 
Si une publication échoue, l'entrée reste dans l'outbox et est retentée après un délai, avec un blocage temporaire de l'agrégat pour éviter les conflits. 
Les requêtes SQL évitent les entrées non prêtes, et après succès, l'entrée est supprimée. 


## Tâche 3 — Journal d'événements

### 1. Expliquer le rôle du journal d'événements dans le système de gestion des événements.

Le journal d'événements permet un stockage immuable et append-only des événements de domaine. 
Il inclut des métadonnées comme `aggregate_type`, `aggregate_id`, `aggregate_version`, `event_type`, et un payload JSON, 
servant à l'audit et permettant de rejouer l'historique des états du système.

### 2. Pourquoi l'interface EventLogRepository ne comporte-t-elle qu'une seule méthode append ? Pourquoi n'y a-t-il pas de méthode pour récupérer les événements ou les supprimer ?

L'interface `EventLogRepository` ne comporte qu'une seule méthode `append` car elle suit une conception append-only immuable, 
où les événements ne sont jamais effacés pour préserver l'intégrité historique. 
Les lectures ne sont pas exposées via ce repository ; elles se font plutôt via les vues matérialisées et l'outbox, 
ce qui renforce la séparation CQRS et protège l'intégrité des données en évitant les modifications ou suppressions accidentelles.

### 3. En tirant vos conclusions de votre réponse à la question 2 et de l'analyse de l'application (Objets liés à l'event log, schéma de base de données), déterminez les implications de cette conception sur la gestion des événements dans l'application et quelles pourraient être les autres usages du journal d'événements.

Cette conception append-only implique une gestion des événements axée sur l'immuabilité et la traçabilité, forçant une séparation stricte entre écriture et lecture via CQRS. 
Les implications incluent une meilleure auditabilité et la possibilité de reconstruire les agrégats via event-sourcing. 
D'autres usages possibles sont l'analyse de données et l'intégration avec des systèmes externes via projection.

## Tâche 4 — Limites de CQRS

### 1. Identifier et expliquer les principales limites de l'architecture CQRS dans le contexte de l'application.

Dans le contexte de l'application, les principales limites de CQRS incluent une complexité accrue due à la gestion de deux modèles (commande et requête), 
une cohérence éventuelle avec latence entre écriture et lecture, 
une duplication des données entre les vues matérialisées et les sources, 
un coût de maintenance élevé pour synchroniser les projections, 
et des risques en cas de projections multiples ou d'erreurs partielles qui peuvent désynchroniser les vues.

### 2. Quelles limites intrinsèques à CQRS sont déjà compensées par la mise en œuvre actuelle de l'application ?

Certaines limites intrinsèques à CQRS sont compensées par l'implémentation actuelle, notamment l'atomicité via l'outbox transactionnel
et les mécanismes de retries pour gérer les erreurs sans perdre d'événements.

### 3. Quelles autres limites pourraient être introduites par cette mise en œuvre ?

Cette mise en œuvre introduit des limites supplémentaires. 
D'abord, le blocage temporaire d'un agrégat en cas d'erreur de projection : 
si une projection échoue, l'agrégat est bloqué pour éviter les conflits, ce qui peut ralentir les opérations et réduire la disponibilité du système. 
Ensuite, une dépendance forte à la base de données pour l'orchestration des événements : 
tout passe par la DB (outbox, polling), ce qui peut surcharger la base et limiter les performances. 

### 4. Que se passerait-il dans le cas d'une projection multiple (un évènement donnant lieu à plusieurs actions conjointes mais de nature différente) ?

Dans le cas d'une projection multiple où un événement déclenche plusieurs actions conjointes de natures différentes, 
il y a un risque de non-atomicité entre les différents projecteurs, pouvant mener à des incohérences si l'un échoue.






