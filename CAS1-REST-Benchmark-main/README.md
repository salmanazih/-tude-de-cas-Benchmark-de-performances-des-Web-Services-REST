# Étude de cas — Benchmark de performances des Web Services REST



Généré en SQL (`sql/generate-data.sql`), **exactement le volume du sujet** :

```
 categories | 2000
 items      | 100000
 db_size    | 210 MB
 avg description length: 1680 caractères  -> payload unitaire ~1,7 KB
```

## Réponses réellement renvoyées

Variante C — JSON plat, projection DTO :

![Variante C](docs/01-variant-c-json.png)

Variante D — HAL, avec `_links`, `_embedded` et la collection `item` dupliquée :

![Variante D](docs/02-variant-d-hal.png)

**Coût du HAL mesuré** : pour `size=50`, **109 081 octets** (D) contre **89 633 octets** (C), soit **+21,7 %** de bande passante pour la même donnée métier.

## T2 — Résultats de charge

Scénario **READ-heavy** (50 % items, 20 % items par catégorie, 20 % catégorie→items, 10 % catégories), 50 VUs, 100 s :

| Mesure | C : @RestController | D : Spring Data REST | Écart |
|---|---|---|---|
| **RPS** | **440** | **372** | **−15 %** |
| p50 | 95,6 ms | 95,1 ms | ≈ |
| p95 | **145,7 ms** | **182,2 ms** | **+25 %** |
| p99 | 177,0 ms | 225,1 ms | +27 % |
| Erreurs | 0,00 % | 0,00 % | = |

Scénario **MIXED** (40 % GET items, 20 % POST items, 20 % GET categories, 10 % POST categories, 10 % GET item), 50 VUs, 75 s :

| Mesure | C | D | Écart |
|---|---|---|---|
| **RPS** | **582** | **534** | **−8 %** |
| p50 | 64,1 ms | 64,1 ms | = |
| p95 | **133,0 ms** | **151,4 ms** | +14 % |
| Erreurs | 0,01 % | 0,00 % | = |

Scénario **JOIN-filter** (70 % items?categoryId, 30 % item id), 60 VUs, 70 s — variante C uniquement, pour isoler l'effet du `join fetch` :

| Stratégie | RPS | p95 | p99 |
|---|---|---|---|
| `findByCategoryId` + DTO *(projection → N+1 évité par le DTO)* | **3 541** | 26,7 ms | 34,5 ms |
| `findByCategoryIdJoinFetch` | 3 383 | 28,0 ms | 36,5 ms |

**Résultat contre-intuitif** : le `join fetch` est **2 % plus lent**. Comme le DTO ne lit que `category.id` (pas d'accès au proxy), il n'y a pas de N+1 à corriger — et le `join fetch` ajoute un tri/dédoublonnage de la page côté Hibernate. Le commentaire « variante anti-N+1 » du sujet suppose un payload qui expose le nom de la catégorie ; avec un DTO ne lisant que l'id, l'avantage disparaît.

## T6 — Incidents rencontrés (et corrigés)

| Variante | Erreur | Cause réelle | Correction |
|---|---|---|---|
| C | HTTP 500 `HttpMessageNotWritableException` sur `/items` | `open-in-view=false` + entité avec `@ManyToOne(LAZY)` → proxy non sérialisable hors session | projection `ItemDto` explicite |
| D | `Ambiguous search mapping` au démarrage | deux surcharges `findByCategoryId` (List et Page) mappées sur la même route `/search/findByCategoryId` | suppression de la surcharge non paginée |
| D | **19,8 % d'erreurs** sur POST | Spring Data REST envoie l'association comme URI (`…/categories/5`) que Jackson ne sait pas désérialiser | `@JsonCreator(DELEGATING)` sur `Category` reconstruisant l'id depuis l'URI |

Le troisième incident est le plus instructif : il illustre que **Spring Data REST n'est pas « gratuit »** — l'écriture d'entités reliées demande de traiter le format HAL en entrée.

## T7 — Synthèse

| Critère | Meilleure variante | Écart | Pourquoi |
|---|---|---|---|
| Débit (RPS) | **C** | −15 % (lecture) / −8 % (mixte) | pas d'assemblage HAL, sérialisation directe du DTO |
| Latence p95 | **C** | +25 % (lecture) / +14 % (mixte) | temps CPU de construction des `_links` sous charge |
| Stabilité | égalité | 0 % vs 0 % | après correction de la désérialisation |
| Empreinte payload | **C** | −21,7 % | HAL duplique la collection sous `_embedded` |
| Exposition relationnelle | **D** | — | endpoints et liens générés automatiquement, zéro code |

## Recommandations

- **CRUD rapide à exposer, équipe réduite, clients tolérants à HAL** → Spring Data REST (variante D). Coût : −15 % de débit et +22 % de payload, largement compensés par l'absence de code de contrôleur.
- **API publique à fort trafic ou payload contraint (mobile)** → `@RestController` + DTO (variante C). Contrôle total du contrat, meilleur débit, payload minimal.
- **Lectures filtrées avec associations** → mesurer avant d'ajouter un `join fetch` : avec une projection DTO limitée aux clés étrangères, il n'apporte rien et coûte 2 %.
- **Ne pas exposer d'entités JPA directement** : `open-in-view=false` est la bonne pratique, mais elle impose des DTO ou des projections — le 500 rencontré ici se produirait en production.

## Structure

```
CAS1-REST-Benchmark/
├── pom.xml                        # parent multi-modules
├── variant-c-restcontroller/      # port 8091
├── variant-d-springdata/          # port 8092
├── sql/schema.sql                 # schéma du sujet
├── sql/generate-data.sql          # 2000 catégories + 100000 items
└── scripts/
    ├── read-heavy.js              # scénario READ-heavy (k6)
    ├── mixed.js                   # scénario MIXED
    └── join-filter.js             # scénario JOIN-filter avec/sans join fetch
```


