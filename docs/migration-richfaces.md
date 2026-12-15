# Migration depuis RichFaces

## Objectif

Migrer l'interface d'une application RichFaces 4.x vers le DSFR **sans réécrire ses pages** :

```sh
find src/main/webapp -name '*.xhtml' -exec sed -i \
  -e 's/\<rich:/dsfr:/g' \
  -e 's/xmlns:rich=/xmlns:dsfr=/g' {} +
```

- **Les deux expressions sont nécessaires.** La déclaration `xmlns:rich="…"` contient `rich=` et
  non `rich:` : avec `s/rich:/dsfr:/g` seul, elle reste inchangée, et les balises `dsfr:` utilisent
  un préfixe non déclaré. Le XML est alors invalide et la page ne se charge pas.
- `\<` (début de mot, GNU sed) évite de toucher un mot qui se terminerait par `rich:` (p. ex.
  `enrich:`). Sur macOS (BSD sed), utiliser `gsed`, ou `[[:<:]]` à la place de `\<`.

Le script [`scripts/migrate-richfaces.sh`](../scripts/migrate-richfaces.sh) applique exactement cette
commande à un dossier.

Pour que cette commande suffise, dsfr-faces fournit une **couche de compatibilité RichFaces**, le module
`dsfr-faces-richfaces-compat` : mêmes noms de balises, mêmes attributs, mêmes fonctions EL, mais un rendu
DSFR. Elle est encore partielle (voir [l'état du module](#module-de-compatibilité-dsfr-faces-richfaces-compat)
et la [feuille de route](roadmap.md), phase 1).

Démonstration : le showcase contient une page RichFaces d'origine
(`dsfr-faces-showcase/src/main/richfaces/inscription.xhtml`). Le build la migre avec le script et la
publie sous `/richfaces/inscription.xhtml`, et les tests Playwright vérifient qu'elle fonctionne.

## Deux chemins de migration

| | Migration **obligatoire** | Migration **facultative** |
|---|---|---|
| Avant | inventaire ([`scripts/inventory-richfaces.sh`](../scripts/inventory-richfaces.sh)) : ce qui bloquera | |
| Outil | `sed` ([`scripts/migrate-richfaces.sh`](../scripts/migrate-richfaces.sh)) | `dsfr-faces-migrate` ([`scripts/migrate-fields.sh`](../scripts/migrate-fields.sh)), après le `sed` |
| Effet | renomme `rich:` en `dsfr:` ; les pages fonctionnent avec le rendu DSFR | enveloppe chaque libellé + champ + message dans `dsfr:field` : vrai groupe DSFR (état d'erreur, mention obligatoire, liens ARIA) |
| Identifiants, JavaScript | inchangés | inchangés |
| Revue | aucune | relire le diff ; traiter à la main les champs signalés |
| Démonstration (showcase) | `/richfaces/inscription.xhtml` | `/richfaces-fields/contact.xhtml` |
| Tests e2e | `richfaces-migration.spec.ts` | `richfaces-fields.spec.ts` (pages distinctes) |

Les deux chemins sont testés séparément : chacun a ses propres pages RichFaces d'origine
(`src/main/richfaces` et `src/main/richfaces-fields`), migrées à chaque build du showcase.

## Ce que fait réellement le `sed`

Prenons une page RichFaces typique :

```xml
<html xmlns:h="http://java.sun.com/jsf/html"
      xmlns:a4j="http://richfaces.org/a4j"
      xmlns:rich="http://richfaces.org/rich">
  <rich:dataTable value="#{bean.lignes}" var="l" rows="10" id="table">
    <rich:column><f:facet name="header">Nom</f:facet>#{l.nom}</rich:column>
  </rich:dataTable>
  <rich:dataScroller for="table"/>
  <a4j:commandButton value="Ouvrir" oncomplete="#{rich:component('popup')}.show()"/>
  <rich:popupPanel id="popup">…</rich:popupPanel>
</html>
```

Après le `sed` :

```xml
<html xmlns:h="http://java.sun.com/jsf/html"
      xmlns:a4j="http://richfaces.org/a4j"
      xmlns:dsfr="http://richfaces.org/rich">        <!-- l'URI n'a pas changé -->
  <dsfr:dataTable value="#{bean.lignes}" var="l" rows="10" id="table">
    <dsfr:column>…</dsfr:column>
  </dsfr:dataTable>
  <dsfr:dataScroller for="table"/>
  <a4j:commandButton … oncomplete="#{dsfr:component('popup')}.show()"/>   <!-- fonction EL renommée -->
  <dsfr:popupPanel id="popup">…</dsfr:popupPanel>
</html>
```

Ce qu'il faut en retenir :

0. **La déclaration est renommée par la seconde expression** (`xmlns:rich=` → `xmlns:dsfr=`) ; la
   première renomme les balises et les fonctions EL.
1. **En XML, seul l'URI compte, pas le préfixe.** `xmlns:dsfr="http://richfaces.org/rich"` reste lié
   à l'URI RichFaces. dsfr-faces doit donc déclarer une taglib de compatibilité dont l'espace de noms
   est **`http://richfaces.org/rich`**. Une fois cette taglib disponible, le `sed` devient un simple
   renommage pour la lisibilité : les pages fonctionneraient même sans lui.
2. **`a4j:` n'est pas touché.** Il ne faut pas ajouter `s/a4j:/dsfr:/` : `xmlns:a4j` deviendrait un
   second `xmlns:dsfr` sur la même balise, ce qui est un attribut dupliqué et donc un XML invalide.
   dsfr-faces doit fournir une seconde taglib à l'URI **`http://richfaces.org/a4j`**.
3. **Les fonctions EL sont renommées aussi** : `#{rich:component('x')}` devient
   `#{dsfr:component('x')}`. La taglib de compatibilité doit donc déclarer `component`, `clientId`,
   `element`, `findComponent`, `isUserInRole` et `jQuerySelector`.
4. **Les balises `h:`, `f:` et `ui:` ne bougent pas.** Les anciens espaces de noms
   (`http://java.sun.com/jsf/*`, `http://xmlns.jcp.org/jsf/*`) sont toujours acceptés par
   Mojarra 4.1.17 et MyFaces 4.1.4 (`xmlns.jcp.org` vérifié par les tests e2e sur les deux). Un
   `h:inputText` ou `h:commandButton` reçoit les classes DSFR grâce au module `dsfr-faces-html` : voir
   [les composants `h:` standard](#les-composants-h-standard).

## Prérequis hors `sed`

RichFaces 4.5 cible JSF 2.x (`javax.faces`), alors que dsfr-faces cible Jakarta Faces 4.1
(`jakarta.faces`). Avant le `sed`, il faut donc :

| Étape | Outil | Remarque |
|---|---|---|
| Passer de `javax.*` à `jakarta.*` (Java, `web.xml`, `faces-config.xml`, `beans.xml`) | OpenRewrite (`org.openrewrite.java.migrate.jakarta.JakartaEE10`) ou Eclipse Transformer | Les `.xhtml` ne sont presque pas concernés |
| **Retirer les jars RichFaces** et ajouter `dsfr-faces-richfaces-compat` (qui tire `dsfr-faces-core`) | `pom.xml` | voir [pourquoi](#pourquoi-retirer-richfaces) |
| Remplacer les managed beans JSF (`@ManagedBean`, supprimés dans Faces 4.0) | CDI `@Named` + scopes CDI | OpenRewrite propose une recette |
| Retirer les paramètres `org.richfaces.*` du `web.xml` | à la main | skin, `enableControlSkinning`, push… |
| Adapter le code Java qui utilise l'API RichFaces | à la main | `org.richfaces.model.*` (`SortOrder`, `ExtendedDataModel`, `Filter`), `UIDataTable`, `ExtendedDataTableState`… ; `org.richfaces.event.FileUploadEvent` et `org.richfaces.model.UploadedFile` deviennent `fr.gouv.dsfr.faces.event.FileUploadEvent` et `fr.gouv.dsfr.faces.model.UploadedFile` (mêmes méthodes principales) ; l'envoi `a4j:push` (`TopicsContext`, `TopicKey`) devient `@Inject @Push(channel = "…") PushContext` (API Faces) ; `org.richfaces.event.TreeSelectionChangeEvent`, `org.richfaces.component.AbstractTree` et `org.richfaces.event.DropEvent` deviennent `fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent`, `fr.gouv.dsfr.faces.component.DsfrTree` et `fr.gouv.dsfr.faces.event.DropEvent` ; de même, `ItemChangeEvent`, `ItemChangeListener`, `PanelToggleEvent`, `PanelToggleListener`, `TreeToggleEvent`, `TreeToggleListener` et `TreeSelectionChangeListener` passent de `org.richfaces.event` à `fr.gouv.dsfr.faces.event` (mêmes méthodes principales) ; `StringChartDataModel` devient une `Map` (x vers y) |
| Activer le websocket Faces si les pages utilisent `a4j:push` | `web.xml` | `jakarta.faces.ENABLE_WEBSOCKET_ENDPOINT` = `true` |
| Remplacer les usages de skin dans les pages ou CSS (`#{richSkin.*}`, `#{a4jSkin.*}`) | à la main | variables CSS du DSFR |
| Remplacer le CSS spécifique (`.rf-*`, `.rich-*`) | à la main | ne s'applique plus |

### Pourquoi retirer RichFaces

On ne peut pas garder RichFaces pour `a4j:` (ni pour le reste) sous Jakarta Faces 4.1 :

- **Plus maintenu, et en `javax`.** Les dernières versions sont `org.richfaces` 4.5.17.Final (juin 2016)
  et la reprise communautaire `com.github.albfernandez.richfaces` 4.6.21.ayg (janvier 2023). Les deux
  sont compilées pour `javax.faces` (JSF 2.x, Java 8).
- **JavaScript incompatible.** Même convertie en `jakarta` (Eclipse Transformer), la partie JS appelle
  `jsf.ajax`, supprimé par Faces 4.0 (remplacé par `faces.js` / `faces.ajax`).
- **Conflit d'URI.** Le jar RichFaces déclare lui-même `http://richfaces.org/a4j` et
  `http://richfaces.org/rich`, les URI que reprend la couche de compatibilité.
- **Mélange de styles.** Il ramènerait jQuery 1.x et les skins RichFaces (`rf-*`) à côté du DSFR.

`a4j:` n'est pas réécrit pour autant : la couche de compatibilité délègue à l'ajax standard de Faces
(`AjaxBehavior`, celui de `f:ajax`), avec les valeurs par défaut de RichFaces.

## Module de compatibilité `dsfr-faces-richfaces-compat`

```xml
<dependency>
  <groupId>fr.gouv.dsfr</groupId>
  <artifactId>dsfr-faces-richfaces-compat</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

### Ce qui est pris en charge

| Élément | Comportement |
|---|---|
| `rich:messages` | `dsfr:messages` (alertes DSFR), `ajaxRendered` par défaut |
| `rich:dataTable`, `rich:column`, `rich:dataScroller`, `rich:panel`, `rich:collapsiblePanel`, `rich:accordion`, `rich:accordionItem`, `rich:tabPanel`, `rich:tab`, `rich:popupPanel`, `rich:calendar`, `rich:select` | composants `dsfr:` équivalents, voir [composants.md](composants.md) |
| `a4j:commandLink` | `dsfr:commandLink` avec ajax sur `action`, comme `a4j:commandButton` |
| `rich:message` | `dsfr:message` (`fr-messages-group`), `ajaxRendered` par défaut |
| `a4j:ajax` | `AjaxBehavior` standard. Imbriqué : sur le composant parent. Englobant (`<a4j:ajax>` autour de composants) : sur chaque composant du corps qui gère l'événement ; un composant qui a déjà son propre ajax pour cet événement le garde. Prend en charge `event` (par défaut, l'événement par défaut de chaque composant), `execute` (par défaut `@this`), `render`, `listener` (avec ou sans `AjaxBehaviorEvent`), `disabled`, `immediate`, `resetValues`, `limitRender`, `status`, `onbegin`, `onbeforedomupdate`, `oncomplete`, `onerror` et `delay` |
| `a4j:commandButton` | `dsfr:button` avec ajax sur `action`. `execute` vaut `@form` par défaut ; `render`, `oncomplete`, `limitRender`, `status`… comme pour `a4j:ajax`. `onclick` est exécuté avant la requête (`return confirm(…)` l'annule). Les `f:param` et `a4j:param` enfants sont envoyés avec la requête. |
| `a4j:outputPanel` | `span` (ou `div` avec `layout="block"`) toujours rendu avec son identifiant : cible `render` d'un contenu affiché sous condition. `ajaxRendered="true"` le rafraîchit à chaque requête. |
| `a4j:status` | Indicateur de requête : contenu `start` pendant la requête, `stop` ensuite, `error` après une erreur (attributs `startText` / `stopText` / `errorText`, facettes, `*Style`, `*StyleClass`, `onstart`, `onstop`, `onsuccess`, `onerror`). Sans `name` : suit les requêtes qui ne nomment pas d'indicateur ; avec `name` : seulement celles dont la source porte `status="nom"`. Rendu avec `role="status"`. |
| `a4j:region` | Les contrôles a4j qu'elle contient traitent la région par défaut (au lieu du formulaire ou de `@this`) ; `execute="@region"` la désigne (toute la vue sans région). Rendue en `<div style="display:contents">`, sans effet sur la mise en page. |
| `a4j:param` | Paramètre de requête (`name`, `value`) dans une commande ou un `a4j:jsFunction`. Sa valeur est convertie (attribut `converter`, sinon selon le type d'`assignTo`) puis écrite dans `assignTo`, avant l'action. `noEscape="true"` : `value` est une expression JavaScript évaluée au clic. |
| `a4j:jsFunction` | Fonction JavaScript globale (`name`) qui envoie une requête ajax (`action`, `execute`, `render`, `oncomplete`…) ; ses arguments sont les `a4j:param` enfants, dans l'ordre. `execute` vaut `@form` par défaut. |
| `a4j:poll` | Requête ajax toutes les `interval` ms (1000 par défaut) tant que `enabled` ; la suivante part quand la précédente est terminée. Rafraîchir le composant applique un nouvel `enabled` ; `ontimer` peut annuler un envoi. `execute` vaut `@this` par défaut, pour ne pas valider le formulaire. |
| `a4j:repeat` | `ui:repeat` de l'implémentation, avec les noms RichFaces : `rows`, `first`, `iterationStatusVar` (`index`, `first`, `last`, `even`, `odd`). Un `rows` plus grand que la liste est accepté. |
| `a4j:actionListener` | Écouteur d'action du composant parent : `listener` (méthode avec ou sans `ActionEvent`), `type` ou `binding`. |
| `rich:extendedDataTable` | `dsfr:dataTable` (rendu dégradé) : colonnes figées, redimensionnement, réordonnancement, défilement côté client et sélection de lignes sont ignorés (`frozenColumns`, `selection`, `selectionMode`…). Fonctionne avec `rich:dataScroller` et le tri des colonnes. |
| `rich:autocomplete` | `dsfr:autocomplete` (rendu dégradé) : champ DSFR avec suggestions dans une `datalist` native, affichées par le navigateur, avec un texte par suggestion (pas de disposition en colonnes). `mode="client"` : toutes les suggestions sont rendues avec la page (`autocompleteList`, ou `autocompleteMethod` appelé avec un préfixe vide). `cachedAjax` (par défaut) et `lazyClient` : à partir de `minChars` caractères, une requête ajax récupère les suggestions du préfixe, puis le navigateur filtre ; `ajax` : une requête à chaque frappe. Ces requêtes ne valident rien et ne mettent pas le modèle à jour. `var` et `fetchValue` donnent le texte de chaque suggestion. `tokens`, `autofill`, `selectFirst`, `layout` et `clientFilterFunction` sont ignorés. |
| `rich:togglePanel`, `rich:togglePanelItem` | `dsfr:togglePanel` : un seul élément affiché à la fois, sans style DSFR (le DSFR n'a pas d'équivalent). Tous les éléments sont rendus et le changement se fait dans le navigateur, quel que soit `switchType`. L'élément affiché (`activeItem`) est envoyé avec la requête suivante et réécrit dans son expression. `cycledSwitching` pris en charge ; `itemChangeListener` : voir les écouteurs ci-dessous. |
| `rich:toggleControl` | Sur un événement du parent (son événement par défaut, sinon le clic), affiche un élément d'un `rich:togglePanel`, d'un `rich:tabPanel` ou d'un `rich:accordion` : `targetItem` vaut un nom ou `@first`, `@prev`, `@next` (par défaut) ou `@last` ; `targetPanel` vaut par défaut le panneau englobant. `disableDefault` (vrai par défaut) annule l'action du parent : un `h:commandButton` n'envoie pas le formulaire. |
| `rich:componentControl` | Sur un événement du parent, appelle une méthode de l'API JavaScript des composants cibles (`target`, identifiants séparés par des espaces ou des virgules ; `selector`), puis annule l'action du parent. Méthodes disponibles : `show`, `hide`, `switchToItem`, `switchPanel`. Les `a4j:param` / `f:param` enfants sont les arguments, dans l'ordre (`noEscape="true"` : expression JavaScript, p. ex. `event`). `onbeforeoperation` peut annuler l'appel. Une méthode absente produit un avertissement dans la console. |
| `rich:focus` | Au chargement et après chaque requête ajax, focus sur le premier champ invalide du formulaire (connu du serveur, même s'il n'est pas re-rendu), sinon sur son premier champ ; hors formulaire, toute la page. `preserve="true"` : après une requête ajax, retour à l'élément qui avait le focus. `validationAware="false"` : toujours le premier champ. |
| `rich:placeholder` | Attribut HTML `placeholder` du champ parent (propriété `placeholder` des champs `dsfr:`, attribut transmis tel quel pour les `h:`). `selector` n'est pas pris en charge. |
| `rich:inputNumberSlider` | `dsfr:inputNumberSlider` : curseur DSFR (`fr-range`), valeur au-dessus, bornes en dessous (`showBoundaryValues`). `minValue`, `maxValue`, `step`, `label`. `showInput`, `showArrows`, `showTooltip`, `enableManualInput` ignorés. |
| `rich:inputNumberSpinner` | `dsfr:inputNumberSpinner` : champ DSFR `type="number"`, `minValue`, `maxValue`, `step` ; les flèches sont celles du navigateur (`cycled` ignoré). |
| `rich:list` | `dsfr:list` : `ul`, `ol` ou `dl` (`type`, facette `term`), `rows` / `first`, `rowKeyVar`. |
| `rich:dataGrid` | `dsfr:dataGrid` : cellules sur la grille DSFR, `columns` par ligne à partir du point de rupture md, `elements` = taille de page ; `rich:dataScroller` dans la facette `footer` pagine la grille sans `for`. Les composants des lignes fonctionnent (identifiant, décodage et validation par ligne). |
| `rich:progressBar` | `dsfr:progressBar` : élément `progress` (le DSFR n'a pas de barre de progression), facettes `initial` et `finish` (ou `complete`). `mode="ajax"` : rafraîchissement toutes les `interval` ms tant que `enabled`, chaque requête déclenchant `a4j:ajax event="begin"` ; la barre doit être dans un formulaire. `mode="client"` : `#{rich:component('id')}.setValue(v)`, `getValue()`, `enable()`, `disable()`, macros `{value}`, `{minValue}`, `{maxValue}` dans `label`. |
| `rich:notify`, `rich:notifyMessages`, `rich:notifyStack` | Alertes DSFR dans une pile fixée à l'écran (le DSFR n'a pas de notification). `rich:notify` : une notification à chaque rendu ; `rich:notifyMessages` : une par message, `ajaxRendered` ; `rich:notifyStack` : `position`, `direction`, `method`. `stayTime`, `sticky`, `showCloseButton`, `escape` pris en charge ; `nonblocking`, `nonblockingOpacity`, `showShadow` ignorés. |
| `rich:tooltip` | Infobulle DSFR (`fr-tooltip`) de l'élément parent ou de `target`, au survol et au focus. Contenu écrit avec la page même en `mode="ajax"` ; `showEvent`, `followMouse`, `showDelay`, `direction`… ignorés. |
| `rich:toolbar`, `rich:toolbarGroup` | Barre horizontale sans équivalent DSFR (mise en forme par `dsfr-faces.css`), `location="right"`. `height`, `itemSeparator` ignorés. |
| `rich:dropDownMenu`, `rich:menuItem`, `rich:menuGroup`, `rich:menuSeparator` | Menu déroulant du DSFR, composant **bêta** (maquette publiée, pas encore de code DSFR : balisage et styles dsfr-faces d'après la maquette). Les éléments sont des liens d'action ; `mode` (de l'élément ou du menu) : `server` (par défaut), `ajax` (attributs `render`, `execute`, `oncomplete`…), `client` (`onclick` seul). `rich:menuGroup` est rendu comme un libellé suivi de ses éléments (pas de sous-menus dans le DSFR). Icônes : seules les classes `fr-icon-…`. Fermeture par Échap ou clic extérieur. `jointPoint`, `direction`, `showEvent` ignorés. |
| `rich:panelMenu`, `rich:panelMenuGroup`, `rich:panelMenuItem` | Menu latéral DSFR (`fr-sidemenu`), groupes imbriqués. `activeItem` : élément marqué `aria-current="page"`, groupes dépliés ; activer un élément l'écrit dans l'expression (menu rafraîchi en ajax). `mode` / `itemMode` comme pour les menus déroulants. Les groupes s'ouvrent dans le navigateur (`groupMode` ignoré) ; attributs d'icônes et `itemChangeListener` ignorés. |
| `rich:validator` | Pas de validation côté client : une requête ajax (`execute="@this"`) sur `change` (par défaut) ou `event`, imbriquée dans un champ ou autour de plusieurs. Les validateurs sont ceux des champs ; les messages sont mis à jour par `rich:message` / `rich:messages` (`ajaxRendered`). |
| `a4j:queue`, `a4j:attachQueue`, `a4j:log` | Acceptées et ignorées, avec un avertissement par balise en mode Development : les requêtes ne sont ni mises en file ni retardées (l'implémentation Faces n'envoie déjà qu'une requête ajax à la fois), et il n'y a pas de journal ajax. |
| `a4j:outputPanel` (comportements) | Accepte des comportements client sur les événements souris et clavier (`rich:toggleControl`, `rich:componentControl`, `a4j:ajax`), le clic par défaut. |
| `rich:contextMenu` | `dsfr:contextMenu` : même rendu que le menu déroulant (DSFR **bêta**), ouvert au pointeur sur `showEvent` (`contextmenu` par défaut : clic droit, touche Menu, Maj+F10) dans `target` (par défaut le parent). Focus sur le premier élément, fermeture par Échap, clic extérieur ou sur un élément. `mode` et `rich:menuItem` comme pour `rich:dropDownMenu`. `#{rich:component('menu')}.show(event)` / `.hide()`. `attached`, `direction`, `jointPoint`… ignorés. |
| `rich:hashParam` | Dans `rich:componentControl` : ses `a4j:param` / `f:param` (`name`, `value`, `noEscape`) forment un objet JavaScript passé comme argument suivant de l'opération (`show(event, {top: …, left: …})`). La modale DSFR décide de sa taille et de sa position : l'objet est transmis mais ignoré par `show`. |
| `rich:editor` | `dsfr:editor` (rendu dégradé) : zone de texte DSFR (10 lignes) où la valeur HTML est modifiée telle quelle ; le DSFR n'a pas d'éditeur riche. Événement `dirty` envoyé à chaque saisie ; facette `config`, `toolbar`, `skin`, `lang` ignorés. |
| `rich:inplaceInput`, `rich:inplaceSelect` | `dsfr:inplaceInput` (champ DSFR) et `dsfr:inplaceSelect` (liste déroulante DSFR) toujours modifiables : pas d'édition sur place, ni visible ni accessible au clavier. `defaultLabel` : texte indicatif, ou première option vide ; nom accessible sans `label`. `editEvent`, `showControls`, `saveOnBlur`… ignorés. |
| `rich:pickList`, `rich:orderingList` | `dsfr:pickList` / `dsfr:orderingList` : listes `select multiple` natives (`fr-select`) et boutons DSFR (Ajouter, Tout ajouter, Retirer, Tout retirer ; Premier, Monter, Descendre, Dernier avec `orderable`), double clic dans une liste de choix. Valeur envoyée dans l'ordre ; `orderingList` réécrit la valeur dans le nouvel ordre. Avec `var` et `rich:column`, texte des colonnes (sans images). `a4j:ajax` à chaque déplacement. `listWidth`, `listHeight`… ignorés. |
| `rich:fileUpload` | `dsfr:fileUpload` : ajout de fichiers DSFR ; les fichiers partent aussitôt choisis par une requête ajax multipart, `fileUploadListener` est appelé par fichier (avec `fr.gouv.dsfr.faces.event.FileUploadEvent`), puis `a4j:ajax event="uploadcomplete"`. `acceptedTypes` (navigateur et serveur, `ontyperejected`), `maxFilesQuantity` (navigateur), `maxFileSize` (serveur). Pas de liste de fichiers ni de bouton d'envoi : l'application affiche les fichiers reçus. |
| `rich:graphValidator` | `dsfr:graphValidator` : validation Bean Validation de l'objet `value` (contraintes sur plusieurs champs), sur une copie qui reçoit les nouvelles valeurs des champs, avant la mise à jour du modèle (après, si l'objet ne peut pas être copié). Messages pour l'identifiant du composant (`rich:messages for="gv"`), `summary`, `groups`. |
| `a4j:push` | Websocket Faces standard (`f:websocket`, créé dans le composant) : canal = `address` (caractères autres que lettres, chiffres, `-`, `_` et `.` remplacés par `_`), portée application. `ondataavailable` (`event.rf.data` : le message) puis `a4j:ajax event="dataavailable"` ; `onsubscribed`, `onerror`. `scope` (extension dsfr-faces) : `session` ou `view`. Côté serveur, `@Inject @Push(channel = "…") PushContext` remplace `TopicsContext` ; `web.xml` : `jakarta.faces.ENABLE_WEBSOCKET_ENDPOINT=true`. |
| `rich:tree`, `rich:treeNode`, `rich:treeModelAdaptor`, `rich:treeModelRecursiveAdaptor` | `dsfr:tree` : listes imbriquées, boutons de dépliage (`aria-expanded`), nœuds dépliés conservés ; modèle `javax.swing.tree.TreeNode` ou adaptateurs ; `nodeType`, `useDefaultNode`, facette `defaultNode`. Sélection `client`, `ajax` ou `server`, `selectionChangeListener` ; `setRowKey` / `getRowData` comme `AbstractTree`. Dépliage dans le navigateur ; `toggleListener` : voir les écouteurs ci-dessous. Icônes ignorées. |
| `rich:itemChangeListener`, `rich:panelToggleListener`, `rich:treeToggleListener`, `rich:treeSelectionChangeListener` ; attributs `itemChangeListener` (`rich:tabPanel`, `rich:togglePanel`, `rich:accordion`) et `toggleListener` (`rich:collapsiblePanel`, `rich:tree`, `rich:treeNode`) | Écouteurs (`listener`, `type` ou `binding` pour les balises), appelés après la mise à jour du modèle (après Apply Request Values si `immediate`). Les changements faits dans le navigateur (panneau à bascule, accordéon, panneau repliable, nœud d'arbre) sont notifiés aussitôt par une requête ajax qui ne décode que le composant (ses champs ne sont pas validés) et rafraîchit `render` et les composants `ajaxRendered`, sauf `switchType` / `toggleType` `client`. Classes d'événement et d'écouteur dans `fr.gouv.dsfr.faces.event`. |
| `rich:columnGroup` | Dans la facette `header` (ou `footer`) d'un tableau : lignes d'en-tête groupées (`colspan`, `rowspan`, `breakRowBefore`, `scope="colgroup"`). Enfant du tableau : chaque enregistrement sur plusieurs lignes (une par groupe, et à chaque `breakRowBefore`), en-têtes disposés de même ; champs traités ligne par ligne. |
| `rich:collapsibleSubTable`, `rich:collapsibleSubTableToggler` | Lignes du sous-tableau après chaque ligne, pieds de colonnes et facette `footer` ; bouton icône DSFR (`aria-expanded`, `aria-controls`) qui les masque ou les affiche, dans le navigateur (`expandMode` ignoré). Les champs d'un sous-tableau sont traités ligne par ligne (saisie, validation, ajax), y compris quand il est replié. |
| `rich:dragSource`, `rich:dropTarget`, `rich:dragIndicator` | Glisser-déposer HTML ; au dépôt, requête ajax qui évalue `dragValue` dans la ligne de la source et appelle `dropListener` (`fr.gouv.dsfr.faces.event.DropEvent`), `render`, `execute`, `oncomplete`. Alternative au clavier : Entrée ou Espace sur l'élément liste les zones qui l'acceptent. `acceptClass`, `rejectClass` ignorés. |
| `rich:chart` et ses parties | Tableau DSFR des données (le DSFR n'a pas de graphique dans son cœur) : une ligne par x, une colonne par série ; séries de `a4j:repeat` ou `data` (map). Événements et `plotClickListener` jamais déclenchés ; légende, types et styles ignorés. |
| `rich:hotKey` | Raccourci clavier sur le document : `key` (`ctrl+s`, `right`…), `selector` (`#id` d'un composant résolu), `enabledInInput`, `preventDefault`, `onkeydown`, `onkeyup` et comportements (`rich:componentControl`, `a4j:ajax`). |
| `rich:jQuery` | Appel jQuery écrit dans la page (`selector`, `query`, `event`, `timing`, `name`), exécuté **seulement si l'application charge jQuery** (RichFaces le fournissait, dsfr-faces non) ; sinon, avertissement dans la console. À réécrire sans jQuery de préférence. |
| `a4j:mediaOutput` | Contenu produit par `createContent` (`void m(OutputStream, Object data)`) avec `value` comme `data`, servi à une URL de ressource (selon le mapping de la `FacesServlet`) ; `element` (`a` par défaut, `img`, `object`…), `mimeType`, `cacheable`, `uriAttribute`, `f:param` ajoutés à l'URL. `value` est gardée en session (sérialisable). Comme avec RichFaces, la méthode est appelée hors de la vue : son bean ne doit pas être `@ViewScoped`. |
| Fonctions EL | `clientId`, `component`, `element`, `findComponent`, `isUserInRole` et `jQuerySelector` |
| En-tête | Les ressources DSFR (`dsfr:head`) sont ajoutées automatiquement au `h:head` des vues qui n'ont pas de `dsfr:head`, comme RichFaces injectait les siennes |

Détails :

- **Recherche des identifiants à la RichFaces.** Pour `render`, `execute`, `for` et les fonctions EL, la
  recherche est relative au composant, puis s'étend aux conteneurs de nommage englobants, puis à toute
  la vue. Ainsi `render="resume"` trouve un composant situé hors du formulaire, ce que `f:ajax` refuse.
- **`render` et `execute`** acceptent des identifiants séparés par des espaces ou des virgules, ou une
  expression EL.
- **`oncomplete`** s'exécute après la mise à jour du DOM (statut `success` de `faces.ajax`), y compris
  quand la validation échoue, comme dans RichFaces. Les expressions EL dans ces scripts sont évaluées.
- **`ajaxRendered`** : à chaque requête ajax, les composants `ajaxRendered` sont ajoutés aux zones
  rafraîchies, sauf si la requête rafraîchit `@all`, si le composant est déjà dans une zone rafraîchie,
  ou si la source porte `limitRender="true"`. Tout composant peut s'y inscrire avec
  `ajaxRendered="true"`.
- **Désactiver l'injection de l'en-tête** :

  ```xml
  <context-param>
    <param-name>fr.gouv.dsfr.richfaces.AUTO_HEAD</param-name>
    <param-value>false</param-value>
  </context-param>
  ```

  Ajouter alors `<dsfr:head/>` aux gabarits.

- **Soumission partielle.** Mojarra n'envoie que les champs contenus dans les éléments listés dans
  `execute` (quand `execute` ne contient ni `@form` ni `@all`). Un identifiant d'`execute` doit donc exister
  dans le DOM : c'est pour cela qu'`a4j:region` rend un `div`. Même règle pour `render` : une cible rendue
  sous condition (`rendered="…"`) doit être placée dans un `a4j:outputPanel`, comme avec RichFaces.
- **`a4j:jsFunction` et `a4j:poll`** doivent être dans un formulaire (comme avec RichFaces) : leur requête
  part de leur élément.

### Mise en page DSFR dans les gabarits migrés

Les composants de mise en page (`dsfr:skiplinks`, `dsfr:header`, `dsfr:navigation`, `dsfr:breadcrumb`,
`dsfr:footer`, `dsfr:link`) n'existent pas dans RichFaces. Ils sont pourtant déclarés aussi dans la taglib
`rich`, comme `dsfr:field`. Après le `sed`, `xmlns:dsfr` désigne l'URI RichFaces : ces balises
s'ajoutent donc directement au gabarit d'une page migrée, sans nouvel espace de noms. Voir
[composants.md](composants.md#mise-en-page--dsfrskiplinks-dsfrheader-dsfrnavigation-dsfrbreadcrumb-dsfrfooter).

### Pas encore pris en charge

- `bypassUpdates`, `data`, `focus` et `requestGroupingId` sont acceptés mais ignorés.
- `a4j:status` sans nom suit toutes les requêtes qui ne nomment pas d'indicateur : il n'est pas limité au
  formulaire ou à la région qui le contient, comme dans RichFaces.
- `a4j:repeat` ne peut pas être piloté par `rich:dataScroller` ; `rowKeyVar` est ignoré.
- `a4j:status`, `a4j:poll` et `a4j:jsFunction` utilisent des scripts en ligne (et `new Function` pour les
  callbacks d'`a4j:status`) : incompatibles avec une CSP stricte.
- `#{rich:component('x')}` renvoie un objet avec `show()` / `hide()` (modale, menu contextuel),
  `switchToItem(nom)` (onglets, accordéons, panneau à bascule ; aussi `@first`, `@prev`, `@next`, `@last`),
  `switchPanel()` (panneau repliable), `setValue()` / `getValue()` / `enable()` / `disable()` (barre de
  progression) et `add()`, `addAll()`, `remove()`, `removeAll()`, `up()`, `down()`, `upTop()`,
  `downBottom()` (listes de choix et ordonnées) ; les autres méthodes de l'API RichFaces n'existent pas.
- `rich:inputNumberSlider` et `rich:inputNumberSpinner` sans `label` : même remarque que pour
  `rich:autocomplete` ci-dessous.
- `itemChangeListener` de `rich:panelMenu` attend un `org.richfaces.event.ItemChangeEvent` : à remplacer par
  `activeItem` lié au bean, ou par l'`action` des éléments.
- `rich:autocomplete` sans `label` : son `h:outputLabel for="…"` vise l'identifiant du composant, porté par
  le groupe DSFR et non par le champ lui-même. Ajouter `label="…"` au composant.
- `rich:editor` sans `label` : comme les autres champs sans libellé, la zone de texte porte l'identifiant
  du composant, donc un `h:outputLabel for="…"` existant fonctionne ; sinon ajouter `label="…"`.
- `rich:fileUpload` : les fichiers sont lus en mémoire ; pas de liste des fichiers en attente, de bouton
  d'envoi, ni de barre de progression (ils partent dès qu'ils sont choisis). `maxFilesQuantity` compte les
  envois depuis le dernier rendu du composant, dans le navigateur.
- `a4j:push` sous MyFaces 4.1.4 : avec un canal de portée application, `PushContext.send` lève une
  `UnsupportedOperationException` (`PushContextImpl`, `addAll` sur un ensemble vide immuable) dès qu'une page
  abonnée au canal a été fermée, ce qui arrive vite en production. Mojarra n'est pas concerné. Contournement :
  `scope="session"` (extension dsfr-faces, transmise à `f:websocket`) quand chaque utilisateur ne doit
  recevoir que ses propres messages ; sinon, attendre une correction de MyFaces. Avec `scope="session"`,
  injecter le `PushContext` dans un bean de portée requête : injecté dans un bean de portée application, sous
  Mojarra, les messages n'arrivent pas (constaté dans le showcase).
- `a4j:push` : les sous-sujets RichFaces (`sujet@sous-sujet`) deviennent un canal à part (`sujet_sous-sujet`) ;
  le format JSON des messages RichFaces n'est pas reproduit (le message envoyé par `PushContext.send` est
  passé tel quel dans `event.rf.data`).
- `a4j:mediaOutput` : `createContent` est appelé par une requête de ressource, hors de la vue (bean de
  portée requête, session ou application) ; 500 contenus au plus par session (les plus anciens sont
  oubliés).
- `rich:graphValidator` : les champs d'un tableau (lignes) ne sont pas recopiés sur la copie de l'objet ;
  l'attribut `type` (validateur RichFaces) est ignoré.
- `rich:tree` : les clés de ligne sont des positions (`"0.2.1"`) ; si le modèle change d'ordre entre deux
  requêtes, la sélection et les nœuds dépliés suivent les positions. Tout l'arbre est rendu (pas de
  chargement des enfants à la demande). `rowKeyConverter` et `selection` ne sont pas pris en charge.
  `TreeToggleEvent` a pour source l'arbre, même pour l'écouteur d'un `rich:treeNode`.
- `rich:chart` : les nombres sont écrits tels quels (`6.9`), sans format selon la langue.
- Écouteurs : l'événement d'un changement fait dans le navigateur est envoyé par une requête de notification
  distincte (un aller-retour par changement), sans les valeurs des champs du panneau. Un
  `rich:panelToggleListener` placé ailleurs que dans un `rich:collapsiblePanel` (par exemple dans un
  `rich:panelMenuGroup`) produit une erreur à la construction de la vue.
- Toutes les autres balises `rich:` et `a4j:` (voir les tableaux ci-dessous).

## Migration facultative : groupes DSFR avec `dsfr:field`

Après le `sed`, les champs `h:` ont les classes DSFR (`dsfr-faces-html`) mais pas le **groupe** DSFR : pas
d'état d'erreur visible, pas de mention obligatoire, message non relié au champ. L'outil
`dsfr-faces-migrate` ajoute ce groupe sans toucher aux identifiants :

```sh
mvn -pl dsfr-faces-migrate package             # une fois
scripts/migrate-fields.sh --dry-run src/main/webapp   # rapport seul
scripts/migrate-fields.sh src/main/webapp             # modifie les fichiers
```

Avant (après le `sed`) :

```xml
<h:outputLabel for="email" value="Adresse électronique"/>
<h:inputText id="email" value="#{bean.email}" required="true">
    <a4j:ajax event="blur"/>
</h:inputText>
<dsfr:message id="emailMessage" for="email"/>
```

Après :

```xml
<dsfr:field id="emailField">
    <h:outputLabel for="email" value="Adresse électronique"/>
    <h:inputText id="email" value="#{bean.email}" required="true">
        <a4j:ajax event="blur"/>
    </h:inputText>
    <dsfr:message id="emailMessage" for="email"/>
</dsfr:field>
```

Règles de l'outil :

- **Motif reconnu :** un `h:outputLabel for="x"`, suivi du champ `id="x"` (`h:inputText`, `h:inputSecret`,
  `h:inputTextarea`, `h:selectOne*`, `h:selectMany*` en menu ou liste), puis éventuellement de son message
  (`h:message`, `rich:message` ou `dsfr:message` avec `for="x"`). Seuls des espaces et des commentaires
  peuvent les séparer.
- **Non enveloppés, et signalés avec leur numéro de ligne :** les champs dans un `h:panelGrid` (chaque
  enfant y est une cellule), ceux sans libellé juste avant, ceux sans `id`.
- **Le reste du fichier est conservé caractère pour caractère.** L'outil insère l'enveloppe et ré-indente
  les lignes enveloppées, jamais à l'intérieur d'une valeur d'attribut, d'un commentaire ou d'un CDATA.
- **Idempotent :** le relancer ne change rien.
- **Préfixe :** `dsfr:field` utilise le préfixe lié à `http://gouv.fr/dsfr-faces`, ou à défaut celui lié à
  `http://richfaces.org/rich` (c'est `dsfr` après le `sed` ; la taglib de compatibilité déclare aussi
  `field`). Sinon, l'outil déclare `xmlns:dsfr="http://gouv.fr/dsfr-faces"`.
- L'identifiant du groupe vaut `{id du champ}Field`, rendu unique dans la page.
- Code de sortie : 0, 1 si un fichier n'est pas du XML bien formé (il est alors laissé tel quel).

Ce que `dsfr:field` apporte, avec `dsfr-faces-html` (voir [composants.md](composants.md#dsfrfield)) :

- l'état d'erreur du groupe (`fr-input-group--error` : libellé rouge, barre latérale) ;
- la mention obligatoire `*` dans le libellé et `aria-required` sur le champ ;
- `aria-describedby` du champ vers son message ;
- l'aide (`hint="…"`, à ajouter à la main).

En ajax, le groupe est rafraîchi automatiquement quand son champ fait partie du `execute` (blur, envoi du
formulaire…), même sans `render`. La seule exception est la frappe (`keyup`, `input`…) dans le champ
lui-même, pour ne pas remplacer le champ en cours de saisie.

Étape suivante possible, au cas par cas : remplacer le groupe par `dsfr:inputText` (meilleur rendu, mais
l'identifiant client du champ devient `{id}-input`).

## Inventaire avant migration

Avant de lancer le `sed`, l'inventaire mesure ce que l'application utilise et ce qui bloquera. Il ne
modifie aucun fichier.

```sh
scripts/inventory-richfaces.sh .                # tout le projet : pages, Java, JS, CSS, configuration, pom
scripts/inventory-richfaces.sh --all src/main   # avec tous les emplacements (fichier:ligne)
```

Comme `migrate-fields.sh`, le script lance le jar `dsfr-faces-migrate`, avec l'option
`java -jar dsfr-faces-migrate.jar --inventory`. Il demande Java 17 ou plus, et le jar doit être à côté du
script (archive d'une release) ou construit dans le dépôt.

L'inventaire s'appuie sur les taglibs `rich.taglib.xml` et `a4j.taglib.xml` du module de compatibilité,
copiées dans le jar au build. Il est donc toujours à jour avec la version utilisée.

Les balises sont reconnues par l'URI de leur espace de noms, quel que soit le préfixe. L'inventaire
fonctionne donc aussi sur des pages déjà migrées (`xmlns:dsfr="http://richfaces.org/rich"`). Les
commentaires XML sont ignorés, ainsi que les dossiers `target`, `build`, `node_modules` et `.git`.

| Section | Contenu |
|---|---|
| **Bloquant** | Ce qui empêche une page de se charger, ou le code de compiler sans les jars RichFaces : balises `rich:` / `a4j:` non prises en charge (avec un remplacement suggéré pour les balises RichFaces 3.3), fonctions EL inconnues (`#{rich:…()}`), autres bibliothèques RichFaces (bac à sable, ancien URI Ajax4jsf), classes Java `org.richfaces.*` et `org.ajax4jsf.*`. |
| **À vérifier** | Ce qui ne bloque pas, mais peut changer le comportement ou le rendu : API `RichFaces.*` non fournie, méthodes appelées sur `#{rich:component('…')}` autres que `show`, `hide`, `switchToItem`, `switchPanel`, `setValue`, `getValue`, `enable`, `disable` et `isEnabled`, jQuery (fourni par RichFaces, absent après migration), classes CSS `rf-*` / `rich-*`, skins (`richSkin`, `a4jSkin`, `org.richfaces.skin`, fichiers `.ecss`), paramètres `org.richfaces.*` de `web.xml` et `faces-config.xml`, dépendances du pom ou de Gradle, attributs non déclarés par la couche de compatibilité. |
| **Pris en charge** | Balises et fonctions EL couvertes, par fréquence. |
| **Résumé** | Pages migrables par le `sed` seul et pages bloquées. Puis les **priorités** : pour chaque élément bloquant, le nombre de pages bloquées et, entre parenthèses, celles où il est la seule cause (les pages qu'il débloquerait à lui seul). |

Les attributs non déclarés sont acceptés par Facelets : la page se charge, mais l'attribut n'a
probablement aucun effet. C'est le cas de `style` sur `rich:panel` ou de `filterValue` sur `rich:column`.

Les classes Java des paquets déclarés par l'application elle-même ne sont pas comptées, même si
l'application vit sous `org.richfaces`.

Exemple, sur le showcase de RichFaces 4.5 (`examples/showcase` du dépôt `richfaces/richfaces`) :

```
== RÉSUMÉ
131 page(s) utilisent RichFaces : 56 migrable(s) par le sed seul, 75 bloquée(s).
Priorités (pages bloquées ; entre parenthèses, pages où c'est la seule cause) :
  rich:extendedDataTable        6 page(s) (4)
  rich:toggleControl            6 page(s) (4)
  rich:componentControl         6 page(s) (3)
  rich:autocomplete             3 page(s) (3)
  rich:focus                    3 page(s) (3)
  …
61 fichier(s) Java référencent des classes RichFaces.
```

Un test unitaire vérifie que les pages RichFaces d'origine du showcase de dsfr-faces n'ont aucun élément
bloquant.

Code de sortie : 0, 1 si une page n'a pas pu être analysée (XML mal formé), 2 si les arguments sont
invalides.

## Correspondances `rich:` → DSFR

Légende de priorité :
- **P1** : indispensable pour migrer une application de gestion typique ;
- **P2** : courant ;
- **P3** : rare ou sans équivalent DSFR ;
- **HP** : hors périmètre.

| Balise RichFaces 4.5 | Composant DSFR | Prio. | Remarques |
|---|---|---|---|
| `rich:messages` | Alerte (`fr-alert`) | P1 | ✅ `dsfr:messages`, `ajaxRendered` par défaut |
| `rich:message` | Message de champ (`fr-message`) | P1 | ✅ `dsfr:message`, `ajaxRendered` par défaut |
| `rich:dataTable`, `rich:column` | Tableau (`fr-table`) | P1 | ✅ `sortBy`, `sortOrder`, `rows`, `rowClasses`, `columnClasses`, `noDataLabel`, facette `header` → titre ; pas de filtres |
| `rich:dataScroller` | Pagination (`fr-pagination`) | P1 | ✅ lié à la table par `for`, ajax |
| `rich:panel` | Carte sans lien (`fr-card fr-card--no-arrow`) | P1 | ✅ facette ou attribut `header` → titre |
| `rich:collapsiblePanel` | Accordéon (`fr-accordion`) | P1 | ✅ côté client, état gardé |
| `rich:accordion`, `rich:accordionItem` | Groupe d'accordéons | P1 | ✅ côté client, `activeItem` gardé |
| `rich:tabPanel`, `rich:tab` | Onglets (`fr-tabs`) | P1 | ✅ `switchType` ajax (défaut) / server / client |
| `rich:popupPanel` | Modale (`fr-modal`) | P1 | ✅ `#{rich:component('id')}.show()` / `.hide()`, `show` |
| `rich:calendar` | Champ date natif (`fr-input`, `type="date"`) | P1 | ✅ conversion vers `Date`, `LocalDate`… ; perte du calendrier riche |
| `rich:select` | Liste déroulante (`fr-select`) | P1 | ✅ `defaultLabel` → première option ; sans saisie filtrante |
| `rich:autocomplete` | Champ + `datalist` | P2 | ✅ `dsfr:autocomplete`, rendu dégradé (pas d'équivalent DSFR), suggestions par ajax ou avec la page |
| `rich:extendedDataTable` | Tableau (`fr-table`) | P2 | ✅ `dsfr:dataTable`, sans colonnes figées, redimensionnement ni sélection |
| `rich:fileUpload` | Ajout de fichier (`fr-upload`) | P2 | ✅ `dsfr:fileUpload`, envoi ajax dès le choix, `FileUploadEvent` dsfr-faces |
| `rich:tooltip` | Infobulle (`fr-tooltip`) | P2 | ✅ `dsfr:tooltip`, parent ou `target`, contenu rendu avec la page |
| `rich:toolbar`, `rich:toolbarGroup` | aucun | P2 | ✅ `dsfr:toolbar`, barre flexible (`dsfr-faces.css`) |
| `rich:dropDownMenu`, `rich:menuItem`, `rich:menuGroup`, `rich:menuSeparator` | Menu déroulant (bêta, maquette seule) | P2 | ✅ `dsfr:dropDownMenu`, d'après la maquette DSFR ; groupes sans sous-menu |
| `rich:panelMenu` et ses enfants | Menu latéral (`fr-sidemenu`) | P2 | ✅ `dsfr:panelMenu`, `activeItem`, trois niveaux au plus |
| `rich:inputNumberSpinner` | Champ `type="number"` | P2 | ✅ `dsfr:inputNumberSpinner` |
| `rich:inputNumberSlider` | Curseur (`fr-range`) | P2 | ✅ `dsfr:inputNumberSlider` |
| `rich:validator`, `rich:graphValidator` | aucun (validation serveur Bean Validation) | P2 | ✅ `rich:validator` en ajax, sans validation côté client ; `dsfr:graphValidator` sur une copie de l'objet |
| `rich:componentControl` | appel de l'API JS | P2 | ✅ `show`, `hide`, `switchToItem`, `switchPanel`, paramètres `a4j:param` |
| `rich:placeholder` | attribut `placeholder` | P2 | ✅ champ parent |
| `rich:focus` | script | P2 | ✅ premier champ invalide (connu du serveur), sinon premier champ ; `preserve` |
| `rich:hotKey` | script | P3 | ✅ `dsfr:hotKey`, raccourcis sur le document, `selector`, comportements |
| `rich:dataGrid`, `rich:list` | grille DSFR + tuiles ou cartes, listes | P3 | ✅ `dsfr:dataGrid`, `dsfr:list` |
| `rich:collapsibleSubTable`, `rich:columnGroup` | `fr-table` (en-têtes groupés) | P3 | ✅ en-têtes groupés, colonnes groupées dans le corps, sous-tableaux repliables et modifiables |
| `rich:togglePanel`, `rich:togglePanelItem`, `rich:toggleControl` | aucun | P3 | ✅ `dsfr:togglePanel`, changement côté client, `activeItem` gardé ; `toggleControl` aussi sur onglets et accordéons |
| `rich:notify*` | Alerte (`fr-alert`) en pile fixée | P3 | ✅ `dsfr:notify`, `dsfr:notifyMessages`, `dsfr:notifyStack` |
| `rich:inplaceInput`, `rich:inplaceSelect` | champ classique | P3 | ✅ `dsfr:inplaceInput`, `dsfr:inplaceSelect`, toujours modifiables (dégradé) |
| `rich:progressBar` | aucun (`<progress>` natif) | P3 | ✅ `dsfr:progressBar`, modes ajax et client |
| `rich:tree`, `rich:treeNode` | aucun (listes et boutons de dépliage, comme `fr-sidemenu`) | P3 | ✅ `dsfr:tree`, `TreeNode` ou adaptateurs, sélection |
| `rich:pickList`, `rich:orderingList` | aucun (select multiple) | P3 | ✅ `dsfr:pickList`, `dsfr:orderingList`, `select multiple` natifs et boutons DSFR |
| `rich:hashParam` | — | P3 | ✅ objet passé à l'opération de `rich:componentControl` |
| `rich:jQuery` | — | P3 | ✅ seulement si l'application charge jQuery (non fourni) |
| `rich:editor` | Zone de texte (`fr-input`) | HP | ✅ `dsfr:editor`, rendu dégradé (HTML modifié comme texte) ; un éditeur riche tiers reste à intégrer à part si besoin |
| `rich:contextMenu` | Menu déroulant (bêta, maquette seule) | HP | ✅ `dsfr:contextMenu`, au pointeur, sans sous-menu |
| `rich:dragSource`, `rich:dropTarget`, `rich:dragIndicator` | — | HP | ✅ glisser-déposer HTML et alternative au clavier |
| `rich:chart` | — (DSFR Chart, paquet à part) | HP | ✅ tableau DSFR des données (dégradé) |

## Correspondances `a4j:` (espace de noms conservé)

| Balise | Implémentation prévue | Prio. |
|---|---|---|
| `a4j:ajax` | ✅ `AjaxBehavior` standard (celui de `f:ajax`), formes imbriquée et englobante | P1 |
| `a4j:commandButton` | ✅ bouton DSFR + ajax implicite (`execute="@form"`) | P1 |
| `a4j:commandLink` | ✅ lien DSFR (`fr-link`) + ajax implicite (`execute="@form"`) | P1 |
| `a4j:outputPanel` | ✅ `span` / `div`, `ajaxRendered` | P1 |
| `a4j:repeat` | ✅ `ui:repeat` de l'implémentation, attributs RichFaces | P1 |
| `a4j:jsFunction` | ✅ fonction JS globale, arguments `a4j:param` | P1 |
| `a4j:status` | ✅ indicateur via `faces.ajax.addOnEvent`, nommé ou non | P2 |
| `a4j:region` | ✅ portée par défaut d'`execute`, `@region` | P2 |
| `a4j:param` | ✅ paramètre de requête + `assignTo` converti, `noEscape` | P2 |
| `a4j:poll` | ✅ minuterie + `faces.ajax.request` | P2 |
| `a4j:actionListener` | ✅ `listener`, `type`, `binding` | P2 |
| `a4j:push` | ✅ `f:websocket` standard, `PushContext` côté serveur | P3 |
| `a4j:queue`, `a4j:attachQueue`, `a4j:log` | ✅ ignorés (avertissement en mode Development) | P3 |
| `a4j:mediaOutput` | ✅ URL de ressource, `createContent` hors de la vue | HP |

## Les composants `h:` standard

Le `sed` ne touche pas `h:inputText`, `h:selectOneMenu`, `h:commandButton`, `h:dataTable`… alors qu'ils
sont majoritaires dans les pages RichFaces. Sans traitement, c'est pire qu'un rendu brut : la remise à zéro
CSS du DSFR retire la bordure des champs natifs, qui deviennent **invisibles**.

Le module **`dsfr-faces-html`** (tiré par `dsfr-faces-richfaces-compat`) règle ce problème sans toucher
aux pages. Il enveloppe le kit de rendu `HTML_BASIC` de l'implémentation par la `RenderKitFactory`
standard : les renderers de Mojarra ou MyFaces produisent toujours le HTML (ajax, attributs
pass-through…), et le module ajoute la classe DSFR à leur élément principal.

| Balises | Classe ajoutée |
|---|---|
| `h:inputText`, `h:inputSecret`, `h:inputTextarea` | `fr-input` |
| `h:selectOneMenu`, `h:selectOneListbox`, `h:selectManyMenu`, `h:selectManyListbox` | `fr-select` |
| `h:outputLabel` | `fr-label` |
| `h:commandButton`, `h:button` | `fr-btn` |
| `h:commandLink`, `h:outputLink`, `h:link` | `fr-link` |
| `h:messages` | rendu en alertes DSFR (comme `dsfr:messages`) |
| `h:message` | rendu en messages DSFR (comme `dsfr:message`) |

- La classe est **fusionnée** avec `styleClass` (sans doublon), elle ne la remplace pas.
- Les champs invalides reçoivent `aria-invalid="true"`.
- Désactiver le module : paramètre de contexte `fr.gouv.dsfr.html.ENABLED=false`.

Limites :

- `h:outputLabel` et `h:message` étant des composants séparés du champ, ce mode ne peut pas produire le
  groupe complet (`fr-input-group`, aide, messages reliés en ARIA). En particulier, **le DSFR n'affiche
  l'état d'erreur d'un champ que par son groupe** (`fr-input-group--error`) : un `h:inputText` invalide
  n'a pas de bordure rouge, l'erreur est signalée par le message voisin et par `aria-invalid`.
- Cases à cocher et boutons radio (`h:selectBooleanCheckbox`, `h:selectOneRadio`…) restent natifs : le
  DSFR les dessine à partir d'une structure (`fr-checkbox-group` avec le libellé juste après) que ces
  balises ne produisent pas.
- `h:dataTable` n'est pas encore traité (le tableau DSFR demande des conteneurs autour de `<table>`).

Les pages sont présentables ; le passage aux balises `dsfr:` reste recommandé pour la conformité RGAA.

## Comportements RichFaces implicites à reproduire

- ✅ `rich:messages` et `rich:message` sont rafraîchis à **chaque** requête ajax (`ajaxRendered`), sans
  `render` explicite. Sans ce comportement, une application migrée perdrait ses messages d'erreur ajax.
- ✅ `a4j:commandButton` et `a4j:commandLink` sont ajax par défaut avec `execute="@form"` (la région
  englobante dans un `a4j:region`).
- ✅ `render` accepte des identifiants séparés par des virgules et des expressions EL, et trouve les
  composants dans toute la vue.
- ✅ Les ressources RichFaces étaient injectées automatiquement : les ressources DSFR le sont aussi.
- ✅ `#{rich:component('id')}` renvoie un objet JS avec `show()`, `hide()`, `switchToItem()`…
  (`RichFaces.component(id)`, au-dessus du JS du DSFR).

## Attributs sans équivalent

Les attributs de présentation RichFaces (`headerClass`, `styleClass`, `style`, `width`, `height`,
`skin`…) seront acceptés pour ne pas casser les pages. Ils seront ignorés, ou appliqués quand c'est
pertinent, avec un avertissement en mode `Development` pour aider à nettoyer les pages progressivement.

## Applications RichFaces 3.3

RichFaces 3.3 utilise les mêmes URI (`http://richfaces.org/rich`, `http://richfaces.org/a4j`) mais
d'autres balises : `rich:modalPanel`, `rich:simpleTogglePanel`, `rich:tabPanel`, `a4j:support`,
`rich:spacer`, `rich:separator`… Ces applications sont souvent en JSF 1.2 / JSP, ce qui demande une
migration préalable vers Facelets. Le support 3.3 se ferait par des alias de balises dans la taglib
de compatibilité (feuille de route, phase 3).
