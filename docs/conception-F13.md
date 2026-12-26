# F13 : clôture d'année et archives en lecture seule

Service : `document-service`. Diagrammes : `uml/seq-f13-cloture-annee.puml` et `uml/seq-f13-consultation-archives.puml`.

## Règles
1. Seul le rôle DIRECTION clôture. Le personnel consulte les archives.
2. Refus (409) si un PV de l'année n'est pas DEFINITIF, ou si l'année est déjà clôturée.
3. La clôture passe `archive = true` sur tous les documents de l'année, enregistre `ClotureAnnee`, puis publie `AnneeCloturee`.
4. Une année clôturée est en lecture seule : ni nouveau document, ni nouvelle version.

## Données
Nouvelle migration (les migrations fusionnées ne sont pas modifiées) :

```sql
CREATE TABLE cloture_annee (
    annee_universitaire VARCHAR(9)   PRIMARY KEY,
    date_cloture        TIMESTAMP WITH TIME ZONE NOT NULL,
    cloturee_par        VARCHAR(100) NOT NULL,
    nombre_documents    INTEGER      NOT NULL
);
CREATE INDEX idx_document_annee ON document (annee_universitaire);
```

La clé primaire empêche deux clôtures simultanées de la même année.

## Classes à prévoir
| Classe | Rôle |
|---|---|
| `ClotureAnnee`, `ClotureAnneeRepository` | entité et accès |
| `ArchiveService` | contrôles, puis clôture dans une transaction |
| `ArchiveController` | `POST /api/archives/{annee}/cloture`, `GET /api/archives` |
| `NotesClient` (Feign) | statut des PV d'une année |
| `VerrouAnnee` | méthode unique appelée avant toute création de document |

`VerrouAnnee` doit être appelé par la génération de PV, les pièces jointes, l'export des redoublants et le relevé.
`AnneeCloturee` est publié après le commit. Limite : l'événement est perdu si Kafka est indisponible à ce moment.

## Erreurs
| Cas | HTTP | code |
|---|---|---|
| Rôle insuffisant | 403 | `ACCES_REFUSE` |
| PV non définitif | 409 | `PV_NON_DEFINITIF` |
| Année déjà clôturée | 409 | `ANNEE_DEJA_CLOTUREE` (proposé) |
| Écriture sur une année clôturée | 409 | `ANNEE_CLOTUREE` (proposé) |
| notes-service indisponible | 503 | à définir |

## Tests
- Clôture réussie : documents archivés, compte correct, un événement publié.
- Un PV provisoire : 409, aucun document modifié.
- Deuxième clôture : 409.
- Rôle SCOLARITE : 403.
- notes-service en panne : aucune modification.
- Génération d'un PV après clôture : 409.
- Une autre année n'est pas touchée.

## Points à trancher en équipe
1. **Liste des PV d'une année** : le contrat de `document-service` ne cite que `GET /api/pv/{id}/deliberation`. Il faut un endpoint de `notes-service` qui liste les PV d'une année avec leur statut. La table `document` ne suffit pas : un PV jamais généré n'y figure pas.
2. **Filtres filière et semestre** : le contrat annonce une consultation par filière et semestre, mais la table `document` n'a aucune de ces colonnes (et `GET /api/archives` n'a pas de paramètre semestre). À ajouter avec le binôme 2.
3. **Année sans aucun PV** : refuser la clôture ? (proposition : oui)
4. **PV définitif sans PDF stocké** : refuser la clôture ? (proposition : oui, sinon l'archive est incomplète)
5. **Relevé (P7) après clôture** : le verrou l'interdit. Faut-il une exception pour les étudiants ?
