# Démarrage

## Prérequis

| Outil | Version |
|---|---|
| Java | 17 ou plus (exigence de Jakarta EE 11) |
| Maven | 3.9 |
| Node.js / npm | inutile : le build télécharge sa propre version (voir ci-dessous) |
| Docker + Compose | pour le showcase et les tests d'intégration ; GNU sed pour la page de migration du showcase (`gsed` sur macOS) |
| Serveur | tout runtime Jakarta EE 11 (Web Profile suffit), ou un conteneur de servlets avec Faces 4.1 et CDI |

## Construire

```sh
mvn clean install
```

Le DSFR est récupéré depuis npm **par le cycle de vie Maven**, dans le module `dsfr-faces-resources` :

1. `generate-resources` :
   - [frontend-maven-plugin](https://github.com/eirslett/frontend-maven-plugin) télécharge Node
     (`<node.version>` du pom parent, actuellement v24.22.2 LTS). L'archive est mise en cache dans le
     dépôt Maven local et décompressée dans `target/node/`.
   - `npm ci` est lancé dans `dsfr-faces-resources/`, d'après `package.json` et `package-lock.json`.
   - l'enforcer vérifie que `node_modules/@gouvfr/dsfr/dist/dsfr.min.css` existe ;
2. `process-resources` : `dist/` est copié (sans les `.map`) dans `META-INF/resources/dsfr` du jar.

Licence du DSFR : le script `preinstall` du paquet `@gouvfr/dsfr` vérifie l'acceptation des
modalités d'utilisation. Le build la déclare avec la variable d'environnement `DSFR_ACCEPT_LICENSE=1`
(configurée dans le pom de `dsfr-faces-resources`), de sorte que le build passe partout, CI comprise.
Le fichier `dsfr-faces-resources/.dsfr.yml` (`accept-license: …`) reste là pour un `npm ci` lancé à
la main dans ce dossier.

Hors ligne, ou pour gagner du temps quand `node_modules/` est déjà présent :
`mvn package -Dskip.installnodenpm -Dskip.npm`.

Monter de version : modifier `@gouvfr/dsfr` dans `dsfr-faces-resources/package.json` et régénérer
`package-lock.json` (`npm install` dans ce dossier, avec le Node de `target/node/` si besoin). Il faut
aussi mettre à jour `<dsfr.version>` dans le pom parent (utilisé pour le cache-busting `?v=`) : les deux
valeurs doivent rester alignées.

### Sans JDK ni Maven en local

```sh
docker run --rm --network host -u "$(id -u):$(id -g)" -v "$PWD":/src -w /src -e HOME=/tmp \
  maven:3.9-eclipse-temurin-17 mvn -B -Dmaven.repo.local=/tmp/m2 clean package
```

`--network host` contourne les erreurs de réseau bridge de Docker rencontrées sur certains postes.

## Utiliser dans une application

```xml
<dependency>
  <groupId>fr.gouv.dsfr</groupId>
  <artifactId>dsfr-faces-core</artifactId>
  <version>0.2.0</version>
</dependency>
```

Les versions sont publiées sur GitHub Packages, qui demande un jeton même pour lire : voir
[publication.md](publication.md#utiliser-une-version-publiée) pour le dépôt Maven et le `settings.xml`.
Pour la version en cours de développement (`-SNAPSHOT`, voir le `pom.xml` racine), installer le dépôt en local
avec `mvn install`.

`dsfr-faces-core` tire `dsfr-faces-resources` (les fichiers DSFR) de façon transitive.

Pour donner le style DSFR aux balises `h:` existantes (`h:inputText`, `h:selectOneMenu`,
`h:commandButton`…), ajouter `dsfr-faces-html`.

Pour une application RichFaces migrée par `sed`, dépendre plutôt de `dsfr-faces-richfaces-compat` (qui
tire `dsfr-faces-core` et `dsfr-faces-html`) et retirer les jars RichFaces : voir
[migration-richfaces.md](migration-richfaces.md#module-de-compatibilité-dsfr-faces-richfaces-compat).

### Configuration recommandée (`web.xml`)

```xml
<!-- Pas de ':' dans les identifiants client (sélecteurs CSS, JS du DSFR) -->
<context-param>
  <param-name>jakarta.faces.SEPARATOR_CHAR</param-name>
  <param-value>-</param-value>
</context-param>
```

Comme `-` devient le séparateur, ne plus utiliser `-` dans les `id` des composants (préférer le camelCase).

Pour des messages de validation en français (`faces-config.xml`) :

```xml
<application>
  <locale-config>
    <default-locale>fr</default-locale>
    <supported-locale>fr</supported-locale>
  </locale-config>
</application>
```

### Page minimale

```xml
<!DOCTYPE html>
<html lang="fr" xmlns:h="jakarta.faces.html" xmlns:f="jakarta.faces.core"
      xmlns:dsfr="http://gouv.fr/dsfr-faces">
<h:head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Mon application</title>
  <dsfr:head/>
</h:head>
<h:body>
  <main class="fr-container" id="contenu">
    ...
  </main>
</h:body>
</html>
```

`<dsfr:head/>` charge les feuilles de style, les icônes, les favicons et les scripts du DSFR, et
initialise le thème (`data-fr-scheme`).

## Essayer le showcase

Le WAR `dsfr-faces-showcase/target/dsfr-faces-showcase.war` se déploie sur n'importe quel serveur
Jakarta EE 11. Le plus simple est de lancer le service `showcase` de `compose.yml` (GlassFish 8.0.5,
implémentation de référence, qui embarque Mojarra 4.1) :

```sh
mvn clean package
docker compose up -d --build --wait showcase
# http://localhost:8080/dsfr-faces-showcase/
# http://localhost:8080/dsfr-faces-showcase/richfaces/inscription.xhtml   (page RichFaces migrée)
docker compose down
```

Après un nouveau build, relancer `docker compose up -d --build --wait showcase` (l'image recopie le WAR).

## Tests d'intégration

Les tests [Playwright](https://playwright.dev/) sont dans `e2e/` et tournent dans Docker, sans rien
installer sur le poste :

```sh
mvn clean package
docker compose up --build --abort-on-container-exit --exit-code-from e2e
docker compose down
```

- Le même WAR est déployé sur deux serveurs, un par implémentation de Faces :
  - `showcase` : GlassFish 8.0.5 et Mojarra 4.1, sur le port 8080 ;
  - `showcase-myfaces` : Tomcat 11, MyFaces 4.1, Weld 6 et Hibernate Validator 9, sur le port 8081. Tomcat
    ne fournit ni Faces, ni CDI, ni Bean Validation : l'image ajoute leurs jars au `WEB-INF/lib` du WAR. Leurs
    versions sont fixées dans `e2e/myfaces/pom.xml`.
- Le showcase active le websocket Faces (`jakarta.faces.ENABLE_WEBSOCKET_ENDPOINT`) pour `a4j:push`. Avec ce
  paramètre, Tomcat signale à l'arrêt de l'application deux `SEVERE … checkThreadLocalMapForLeaks` sur un
  `StartupFacesContextImpl` de MyFaces : avertissement interne à MyFaces, sans effet sur les tests.
- Le service `e2e` attend que les deux serveurs répondent (healthcheck), puis lance `npm ci` et `npm test`
  dans l'image `mcr.microsoft.com/playwright`. Chaque test tourne quatre fois : projets `chromium` et
  `firefox` (Mojarra), `chromium-myfaces` et `firefox-myfaces` (MyFaces). Pour une seule implémentation :
  `npx playwright test --project=chromium-myfaces`.
- Le code de sortie est celui des tests. Le rapport HTML est écrit dans `e2e/playwright-report/`, et les
  traces des tests en échec dans `e2e/test-results/`.
- Le conteneur de test tourne avec l'utilisateur `1000:1000`, pour que `e2e/node_modules` et les
  rapports vous appartiennent. Si votre uid est différent :
  `HOST_UID=$(id -u) HOST_GID=$(id -g) docker compose up …`.
- Le service ne s'appelle pas `app` : `.app` est un domaine de premier niveau en HSTS préchargé, et les
  navigateurs forceraient `https://app`.

Tests couverts :

| Fichier | Vérifie |
|---|---|
| `tests/showcase.spec.ts` | chargement du DSFR, erreurs des champs obligatoires, validation au blur, envoi ajax et non ajax |
| `tests/components.spec.ts` | composants `dsfr:` de la phase 2 (`composants.xhtml`) : champs et conversions, tableau trié et paginé, modale (ajax, API JS), lien d'action, accordéons (état gardé), onglets ajax et client, panneau |
| `tests/layout.spec.ts` | mise en page (`layout.xhtml`) : liens d'évitement (cibles trouvées dans la vue, premier élément focalisable), en-tête (service, liens d'outils, page courante), sous-menu, fil d'Ariane, `dsfr:link` (`outcome`, `f:param`, fragment), recherche ; sur petit écran, menu en modale, fil d'Ariane replié et recherche en modale ; gabarit migré (`layout-migre.xhtml`, `xmlns:dsfr` = URI RichFaces) |
| `tests/richfaces-components.spec.ts` | page RichFaces « catalogue » migrée par `sed` : `rich:dataTable` / `dataScroller`, `a4j:commandLink` + `#{rich:component}.show()`, `rich:panel`, `rich:collapsiblePanel`, `rich:accordion`, `rich:tabPanel`, `rich:calendar`, `rich:select` |
| `tests/richfaces-a4j.spec.ts` | page RichFaces « a4j » migrée par `sed` : `a4j:outputPanel` (`ajaxRendered`, cible d'un contenu conditionnel), `a4j:status` global et nommé, `a4j:param` (`assignTo` converti, `noEscape`, avec `f:param`), `a4j:repeat`, `a4j:actionListener`, `a4j:jsFunction`, `a4j:ajax` englobant, `a4j:region`, `a4j:poll` |
| `tests/richfaces-controls.spec.ts` | page RichFaces « contrôles » migrée par `sed` (phase 3) : `rich:focus` (premier champ, champ invalide après ajax), `rich:placeholder`, `rich:componentControl` (modale), `rich:togglePanel` + `rich:toggleControl` (`@next`, `@prev`, élément nommé, sur un `a4j:outputPanel`, état gardé côté serveur ; aussi sur des onglets), `rich:autocomplete` (`cachedAjax` : une requête par préfixe, modèle inchangé ; `client`), `rich:extendedDataTable` paginé, `a4j:queue` / `attachQueue` / `log` ignorées |
| `tests/richfaces-display.spec.ts` | page RichFaces « affichage et saisie » migrée par `sed` (phase 3, lot 2) : `rich:list` (ordonnée, définitions paginée), `rich:dataGrid` (grille DSFR, un id par ligne, `rowKeyVar`, `dataScroller` du pied), `rich:inputNumberSlider` / `inputNumberSpinner`, `rich:validator` (imbriqué au changement, englobant à la sortie du champ), `rich:progressBar` ajax (`a4j:ajax event="begin"`, facettes) et client (`setValue`), `rich:notify` / `notifyStack` / `notifyMessages` |
| `tests/richfaces-menus.spec.ts` | page RichFaces « menus » migrée par `sed` (phase 3, lot 2) : `rich:toolbar`, `rich:dropDownMenu` (modes ajax, server, client, groupe, fermeture par Échap et clic extérieur), `rich:panelMenu` (menu latéral DSFR, élément actif en ajax), `rich:tooltip` (parent et `target`) |
| `tests/richfaces-advanced.spec.ts` | page RichFaces « saisie avancée » migrée par `sed` (phase 3, lot 3) : `rich:editor` (zone de texte, `a4j:ajax` sur `change`), `rich:inplaceInput` / `inplaceSelect`, `rich:pickList` (déplacement, ordre, colonnes, ajax, double clic), `rich:orderingList` (`itemLabel`, colonnes, nouvel ordre), `rich:graphValidator` (contrainte sur l'objet après celles des champs) |
| `tests/richfaces-media.spec.ts` | page RichFaces « fichiers et médias » migrée par `sed` (phase 3, lot 3) : `rich:fileUpload` (envoi ajax multipart, `uploadcomplete`, format et nombre vérifiés), `a4j:mediaOutput` (image et lien générés), `a4j:push` (websocket, `ondataavailable`, `a4j:ajax`), `rich:contextMenu` (clic droit, clic, Échap, élément ajax), `rich:hashParam` |
| `tests/richfaces-trees.spec.ts` | page RichFaces « arbres » migrée par `sed` (phase 3, lot 4) : `rich:tree` (dépliage à la souris et au clavier, sélection ajax et `selectionChangeListener`, `getRowData`), `rich:treeNode` (types, `useDefaultNode`, facette `defaultNode`), adaptateurs récursifs, `rich:contextMenu` sur un arbre |
| `tests/richfaces-tables.spec.ts` | page RichFaces « tableaux et graphiques » migrée par `sed` (phase 3, lot 4) : `rich:columnGroup`, `rich:collapsibleSubTable` et son bouton, `rich:chart` (tableau des données) |
| `tests/richfaces-interactions.spec.ts` | page RichFaces « glisser-déposer et raccourcis » migrée par `sed` (phase 3, lot 4) : `rich:dragSource` / `dropTarget` (souris, type refusé, clavier), `rich:hotKey` (`rich:componentControl`, `a4j:ajax`), `rich:jQuery` (avec et sans jQuery) |
| `tests/richfaces-listeners.spec.ts` | page RichFaces « écouteurs » migrée par `sed` : `itemChangeListener` (onglets, panneau à bascule, accordéon ; `listener` et `type`), `toggleListener` et `rich:panelToggleListener` (sans validation du contenu), `rich:treeToggleListener` (arbre et nœud), `rich:treeSelectionChangeListener` |
| `tests/richfaces-subtables.spec.ts` | page RichFaces « sous-tableaux modifiables » migrée par `sed` : champs d'un `rich:collapsibleSubTable` (identifiants et libellés par ligne, `a4j:ajax` dans une ligne, validation par ligne avec saisies conservées, enregistrement, sous-tableau replié) |
| `tests/richfaces-grouped-columns.spec.ts` | page RichFaces « colonnes groupées » migrée par `sed` : `rich:columnGroup` dans le corps (deux lignes par enregistrement, en-têtes, `rowspan` / `colspan`, classes), champ et `a4j:ajax` dans le groupe, validation par ligne, tri sur une colonne du groupe |
| `tests/richfaces-fields.spec.ts` | migration facultative, sur une page distincte (`sed` puis `dsfr-faces-migrate`) : groupes `dsfr:field`, mention obligatoire et ARIA, état d'erreur rafraîchi en ajax sans `render`, saisie `keyup` non interrompue, `h:panelGrid` laissé tel quel |
| `tests/richfaces-migration.spec.ts` | page RichFaces migrée par `sed` : en-tête DSFR injecté, classes DSFR sur les `h:` visibles, `rich:clientId`, `a4j:ajax` et `rich:message` (`ajaxRendered`), `a4j:commandButton` avec `render` hors du formulaire et `oncomplete` |

Chaque test échoue aussi si la page écrit une erreur dans la console.

L'outil de migration facultative a aussi des tests unitaires (JUnit), lancés par `mvn package`.

### Version de Playwright

L'image Docker (`compose.yml`) et la bibliothèque `@playwright/test` (`e2e/package.json`) doivent avoir
**exactement la même version** : chaque version de Playwright attend des navigateurs précis. Le script
`e2e/scripts/check-playwright-version.mjs` le vérifie avant les tests (`pretest`) et échoue avec un
message explicite en cas d'écart. Il compare aussi la version installée dans `node_modules`.

Pour monter de version :

1. changer le tag de l'image dans `compose.yml` ;
2. changer la version dans `e2e/package.json` ;
3. régénérer le verrou avec la nouvelle image :

   ```sh
   docker run --rm -u "$(id -u):$(id -g)" -e HOME=/tmp -v "$PWD/e2e":/e2e -w /e2e \
     mcr.microsoft.com/playwright:vX.Y.Z-noble npm install
   ```

Le contrôle se lance aussi sans Docker : `node e2e/scripts/check-playwright-version.mjs`.

Dans GitHub Actions, les mêmes commandes tournent à chaque push et chaque pull request : voir
[publication.md](publication.md).
