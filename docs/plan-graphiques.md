# Plan : vrais graphiques pour `rich:chart` (bonus)

> État : **plan, non commencé.** Version visée : **0.3.0**. Aujourd'hui, `dsfr:chart` (et `rich:chart` après le `sed`) produit un
> tableau DSFR des données. Ce plan ajoute un graphique DSFR Chart **en plus** de ce tableau, de façon
> facultative.

## Objectif

- Afficher les séries de `rich:chart` avec le paquet officiel **DSFR Chart** (`@gouvfr/dsfr-chart`), sans
  changer les pages migrées.
- Garder le tableau de données comme alternative accessible : il reste dans la page, sous le graphique.
- Rien ne change pour une application qui n'active pas les graphiques : même HTML, même poids de page.

## Ce que fournit DSFR Chart

Constaté dans le README et le CHANGELOG du dépôt `GouvernementFR/dsfr-chart`. La page npm n'a pas pu
être consultée : la version est à confirmer.

- **Version :** v2.1.1 (juin 2026).
- **Forme :** des web components (*custom elements*) écrits en Vue 3 sur Chart.js 4. Vue et Chart.js
  sont inclus dans le bundle.
- **Chargement :**
  - un module ES `DSFRChart.js` et sa feuille `DSFRChart.css`, en plus du CSS et du JS du DSFR ;
  - le README conseille le bundle complet dès qu'on utilise plus de deux types de graphiques.
- **Éléments utiles ici :**
  - `line-chart`, `bar-chart` (attributs `horizontal`, `stacked`), `pie-chart` (`fill="true"` pour un
    camembert plein, sinon un anneau), `scatter-chart` et `bar-line-chart` ;
  - pour tous : `name` et `unit-tooltip`.
- **Format des données :** chaînes JSON, par exemple `x='[["1990","2000"]]'`, `y='[[6.9,6.1]]'`,
  `name='["France"]'` ; une liste par série.
- **Mise à jour :** depuis la v2.0.4, tous les attributs sont observés et le graphique se redessine
  quand ils changent.

## Conception

### Activation : facultative, sans toucher aux pages

- **Nouveau module `dsfr-faces-chart`.**
  - Il récupère `@gouvfr/dsfr-chart` par npm (version figée), comme `dsfr-faces-resources` pour le
    DSFR, et le sert sous `META-INF/resources/dsfr-chart`.
  - Sans ce jar, rien ne change.
- **Mode de rendu**, avec le jar présent :
  - le paramètre de contexte `fr.gouv.dsfr.CHART_RENDERING` vaut `table` (défaut) ou `chart` ;
  - un attribut d'extension `rendering` sur `dsfr:chart` est prioritaire sur ce paramètre.
  - Une application migrée active les graphiques par le paramètre, sans modifier ses pages.
  - Le showcase garde `table` par défaut : la page `richfaces/tableaux.xhtml` et sa spec restent
    identiques.
- **Chargement des scripts :**
  - le bundle est ajouté comme ressource de composant (`<script type="module">` + CSS dans `head`)
    seulement si la vue contient un graphique en mode `chart` ;
  - les pages sans graphique ne chargent ni Vue ni Chart.js.

### Rendu

```html
<div id="form-chart" class="dsfr-faces-chart">
  <bar-chart x='[["1990","2000"]]' y='[[6.9,6.1]]' name='["France"]' unit-tooltip="t/hab"
             aria-describedby="form-chart-table"></bar-chart>
  <!-- tableau actuel, inchangé, éventuellement replié dans un accordéon « Données du graphique » -->
  <div class="fr-table">…<table id="form-chart-table">…</table>…</div>
</div>
```

- **Collecte des données :** le renderer actuel la fait déjà (séries, points, `data` en `Map`, axes) ; il
  suffit d'en extraire une méthode commune au tableau et au graphique.
- **Correspondance des types RichFaces :**

  | `chartSeries type` | Élément DSFR Chart |
  |---|---|
  | `line` (toutes les séries) | `line-chart` |
  | `bar` (toutes les séries) | `bar-chart` |
  | `pie` (une seule série) | `pie-chart fill="true"` |
  | `scatter` | `scatter-chart` |
  | un `bar` + un `line` | `bar-line-chart` |
  | autre mélange, valeurs non numériques | tableau seul |

- **Valeurs :**
  - les abscisses sont l'union de celles des séries, dans le même ordre que le tableau ;
  - une valeur manquante devient `null` ;
  - les nombres sont écrits en notation JSON (point décimal), quelle que soit la locale.
- **Libellés :**
  - `chartYAxis label` donne `unit-tooltip` ;
  - `title` sert de légende au tableau et de nom accessible au graphique.
- **Attributs RichFaces toujours ignorés :** `color`, `symbol`, `lineWidth`, `zoom`. Les couleurs
  viennent des palettes DSFR (`selected-palette`), éventuellement exposées en extension.
- **Événements :** `plotClickListener` / `onplotclick` restent ignorés, sauf si le prototype montre que
  DSFR Chart expose un événement de clic exploitable. Le README n'en mentionne pas.

### Ajax

- Après une mise à jour partielle, le navigateur réinitialise les *custom elements* insérés, et un
  attribut modifié redessine le graphique.
- À vérifier par le prototype, sur Mojarra et sur MyFaces.

## Étapes

1. **Prototype (½ j).**
   - Page HTML statique avec le DSFR 1.15.4 et DSFR Chart.
   - À vérifier :
     - chargement en module et absence de conflit avec `dsfr.module.min.js` ;
     - comportement après remplacement du nœud par `faces.ajax` ;
     - poids réel du bundle ;
     - licence du paquet ;
     - événements exposés.
   - Décision « on continue / on s'arrête ».
2. **Module `dsfr-faces-chart` (½ j).** npm + frontend-maven-plugin, ressources, dépendance facultative
   du showcase.
3. **Renderer (1 j).**
   - Extraire la collecte des données.
   - Correspondance des types, sérialisation JSON, mode `table` / `chart`, ressources ajoutées à la
     demande.
   - Tests unitaires du JSON produit : types mixtes, valeurs manquantes, nombres et locale.
4. **Showcase et e2e (1 j).**
   - Nouvelle page `richfaces/graphiques.xhtml`, page RichFaces d'origine avec `rendering="chart"`
     (seul écart, commenté, puisque le paramètre global reste à `table`).
   - Nouvelle spec `richfaces-charts.spec.ts` :
     - élément `line-chart` / `pie-chart` présent avec les bons attributs ;
     - `canvas` dessiné ;
     - tableau toujours présent ;
     - mise à jour ajax d'une série ;
     - aucune erreur de console ;
     - sur les 4 projets.
   - Les specs et pages existantes ne changent pas.
5. **Documentation (½ j).** `composants.md`, `migration-richfaces.md` (activation, correspondances,
   limites), feuille de route.

Charge estimée : **3 à 4 jours**, prototype compris.

## Risques et questions ouvertes

- **Poids :** Vue et Chart.js ajoutent probablement plusieurs centaines de Ko. C'est la raison du
  module séparé et du chargement à la demande.
- **Licence de DSFR Chart :** à vérifier avant de l'embarquer, comme celle du DSFR (`.dsfr.yml`).
- **CSP :** des politiques strictes peuvent bloquer un module ES servi depuis `/dsfr-chart/`. Il faudra
  le documenter.
- **Rythme des versions :** DSFR Chart évolue vite (v2.0 en février 2025, v2.1 en juin 2026). La version
  sera figée et sa mise à jour se fera à la main, comme pour le DSFR.
- **Interaction :** sans événement de clic, `plotClickListener` reste sans effet, comme aujourd'hui.
