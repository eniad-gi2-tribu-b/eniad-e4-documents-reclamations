# eniad-e4-documents-reclamations
Gestion ENIAD – GI2 – E4 Documents et réclamations (document-service, reclamation-service)

| Service | Rôle | Port | Base de données |
|---|---|---|---|
| `document-service` | PV de délibération en PDF, archives, documents des étudiants | 8085 | `document_db` |
| `reclamation-service` | Réclamations des étudiants sur leurs notes | 8084 | `reclamation_db` |

Chaque service a sa propre base PostgreSQL : aucun service ne lit la base d'un autre.

## Fonctionnalités

| Fonctionnalité | Service | Priorité |
|---|---|---|
| **F12** – Stockage des PV au format PDF | `document-service` | Obligatoire |
| **F14** – Réclamation sur les notes | `reclamation-service` | Obligatoire |
| **F13** – Gestion d'archives | `document-service` | Si le temps le permet |
| **P7** – Relevé de notes PDF avec QR code | `document-service` | Si le temps le permet |

## Stack technique

- Java 21, Spring Boot 4.0.10, Maven (wrapper `./mvnw`)
- Spring Web, Bean Validation, Spring Data JPA
- PostgreSQL 16, migrations Flyway
- springdoc-openapi (Swagger UI)
- Docker Compose pour l'infrastructure locale

## Structure du dépôt

```
eniad-e4-documents-reclamations/
├── .github/
│   └── contrats/            contrats OpenAPI et exemples d'événements
├── document-service/        microservice des documents (port 8085)
├── reclamation-service/     microservice des réclamations (port 8084)
├── docs/
│   └── uml/                 diagrammes UML
└── README.md
```

## Prérequis

- Java 21 (le wrapper Maven est fourni, il n'y a pas besoin d'installer Maven)
- Docker Desktop (infrastructure : PostgreSQL, Kafka, Keycloak, MailHog)
- Git

## Lancer le projet en local

### 1. Démarrer l'infrastructure

L'infrastructure est fournie par le dépôt de l'équipe E1 (plateforme). Depuis le dossier où les dépôts sont clonés côte à côte :

```bash
cd gestion-eniad-e1-plateforme/kit-depot-tribu
cp .env.example .env
docker compose up -d
```

Si l'image d'un des services n'est pas téléchargeable, on peut démarrer seulement ceux dont ce dépôt a besoin :

```bash
docker compose up -d postgres kafka keycloak mailhog kafka-ui
```

| Outil | Adresse |
|---|---|
| PostgreSQL | `localhost:5432` (utilisateur `eniad`) |
| Kafka | `localhost:9092` |
| Kafka UI | http://localhost:8090 |
| Keycloak | http://localhost:8180 |
| MailHog | http://localhost:8025 |

Les bases `document_db` et `reclamation_db` sont créées par l'infrastructure.

### 2. Lancer un service

Chaque service a un profil `local` (fichier `application-local.yml`) qui se connecte à sa base.

```bash
cd document-service
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

```bash
cd reclamation-service
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Les identifiants de développement sont lus dans les variables d'environnement `DB_USERNAME` et `DB_PASSWORD`. Sans ces variables, les valeurs par défaut du profil `local` sont utilisées. Aucun secret réel ne doit être ajouté au dépôt.

Au démarrage, Flyway applique automatiquement les migrations de la base du service.

### 3. Vérifier que le service répond

| Service | Santé | Documentation de l'API |
|---|---|---|
| `document-service` | http://localhost:8085/actuator/health | http://localhost:8085/swagger-ui.html |
| `reclamation-service` | http://localhost:8084/actuator/health | http://localhost:8084/swagger-ui.html |

La réponse de santé attendue est `{"status":"UP"}`.

## Build et tests

L'infrastructure doit être démarrée, car les tests chargent le contexte Spring et se connectent à la base.

```bash
cd document-service
./mvnw -B verify -Dspring.profiles.active=local
```

La même commande s'utilise dans `reclamation-service`.

## Base de données et migrations

Les migrations Flyway sont dans `src/main/resources/db/migration` de chaque service. Elles sont datées pour éviter les conflits entre membres de l'équipe :

```
V2026_12_13_1100__creer_table_document.sql
```

Règles :

- une migration déjà fusionnée n'est **jamais modifiée** : on ajoute une nouvelle migration ;
- le nom suit le format `V<année>_<mois>_<jour>_<heure><minute>__<description>.sql` (deux tirets bas avant la description).

## Contrats d'API et d'événements

Les contrats de l'équipe sont dans `.github/contrats/` :

- `document-service.yaml` : contrat OpenAPI de `document-service` ;
- `reclamation-service.yaml` : contrat OpenAPI de `reclamation-service` ;
- `evenements/` : un exemple JSON par événement publié (`PvGenere`, `AnneeCloturee`, `ReclamationDeposee`, `ReclamationAcceptee`, `ReclamationRejetee`).

Après validation, un contrat ne change que par pull request, approuvée par l'équipe qui le consomme.

## Diagrammes UML

Les diagrammes de l'équipe sont dans `docs/uml/`.

### Cas d'utilisation

![Cas d'utilisation d'E4](docs/uml/cas-utilisation-e4.png)

### Diagramme de classes – document-service

![Classes de document-service](docs/uml/classes-document-service.png)

### Diagramme de classes – reclamation-service

![Classes de reclamation-service](docs/uml/classes-reclamation-service.png)

## Workflow Git

- Branches : `main` (livré), `develop` (intégration), `feature/<sujet>` (travail en cours).
- Aucun commit direct sur `main` ni sur `develop` : tout passe par une pull request vers `develop`, relue et approuvée par un pair.
- Messages de commit au format `type(service): description`, avec les types `feat`, `fix`, `test`, `docs`, `refactor`, `chore`.

  ```
  feat(reclamation): dépôt d'une réclamation avec contrôle du délai
  ```

- Les PR sont fusionnées avec **Squash and merge**, puis la branche est supprimée.
- Chaque membre travaille avec son propre compte GitHub, rattaché à son nom.


## Équipe

Équipe E4 – Documents & réclamations, tribu B (GINF2).

| Nom | Compte GitHub |
|---|---|
| ESSAKHI MERYEM |Meryemessakhi22-design |
| HAMMOUTI SAFAE |hammoutisafae0-sudo |
| HASSANI FATIMA |fatimahass707-del |
| MOUSSAID MARWA |MarwaMoussaid |
| OUKHADJOU IKRAME |ikramoukhadjou66-del |
| ZEROUALI MARWA |MarwaZer797 |