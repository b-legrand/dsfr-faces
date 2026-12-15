# Changements

## 0.2.0

Sur le showcase RichFaces 4.5, **130 pages sur 131** sont migrables par le `sed` seul (la dernière utilise
une bibliothèque de balises propre au showcase, pas RichFaces). Tests e2e sur GlassFish 8 / Mojarra 4.1 et
Tomcat 11 / MyFaces 4.1, Chromium et Firefox.

### Ajouts

- **Balises `a4j:`** : `outputPanel` (`ajaxRendered`), `status`, `region`, `param`, `jsFunction`, `poll`,
  `repeat`, `actionListener`, forme englobante de `a4j:ajax`, `push` (websocket Faces standard), `mediaOutput`.
- **Inventaire avant migration** (`scripts/inventory-richfaces.sh`) : balises prises en charge ou bloquantes,
  attributs non déclarés, classes Java `org.richfaces` (avec leur remplacement), JavaScript `RichFaces.*`,
  jQuery, CSS `rf-*`, skins.
- **Mise en page DSFR** : `dsfr:skiplinks`, `dsfr:header` (navigation, sous-menus, recherche),
  `dsfr:breadcrumb`, `dsfr:footer`, `dsfr:link`.
- **Compatibilité RichFaces, phase 3** :
  - contrôles : `rich:focus`, `rich:placeholder`, `rich:componentControl`, `rich:togglePanel` /
    `togglePanelItem` / `toggleControl`, `rich:autocomplete`, `rich:extendedDataTable` (rendu dégradé) ;
  - affichage et menus : `rich:inputNumberSlider`, `rich:inputNumberSpinner`, `rich:list`, `rich:dataGrid`,
    `rich:progressBar`, `rich:notify*`, `rich:tooltip`, `rich:toolbar`, `rich:dropDownMenu` (DSFR bêta),
    `rich:panelMenu`, `rich:validator` ;
  - saisie avancée : `rich:editor` (rendu dégradé), `rich:inplaceInput` / `inplaceSelect`, `rich:pickList` /
    `orderingList`, `rich:fileUpload`, `rich:graphValidator`, `rich:contextMenu`, `rich:hashParam` ;
  - arbres, tableaux, interactions : `rich:tree` et ses adaptateurs, `rich:columnGroup` (en-têtes et corps),
    `rich:collapsibleSubTable` (champs pris en charge), `rich:dragSource` / `dropTarget` / `dragIndicator`
    (avec alternative au clavier), `rich:chart` (tableau des données), `rich:hotKey`, `rich:jQuery` (si
    l'application charge jQuery) ;
  - écouteurs : `rich:itemChangeListener`, `rich:panelToggleListener`, `rich:treeToggleListener`,
    `rich:treeSelectionChangeListener`, attributs `itemChangeListener` et `toggleListener`.
- 82 balises `dsfr:` (78 composants et 4 écouteurs) ; API JavaScript `DsfrFaces.component(id)` étendue.

### Changements de comportement

- Un clic sur « Trier » ne valide ni n'enregistre plus les champs du tableau : les lignes changent d'ordre,
  le tableau est rendu à nouveau depuis le modèle.
- Les composants qui changent d'état dans le navigateur (panneau à bascule, accordéon, panneau repliable,
  nœud d'arbre) envoient une requête ajax de notification **quand ils ont des écouteurs**, sauf
  `switchType` / `toggleType` `client`.

### Code Java des applications

Classes RichFaces à remplacer (l'inventaire les signale) : `FileUploadEvent`, `UploadedFile`,
`TreeSelectionChangeEvent`, `AbstractTree` (→ `DsfrTree`), `DropEvent`, `ItemChangeEvent`,
`PanelToggleEvent`, `TreeToggleEvent` et leurs interfaces d'écouteur passent de `org.richfaces` à
`fr.gouv.dsfr.faces` ; `StringChartDataModel` devient une `Map` ; l'envoi `a4j:push` passe par
`@Push PushContext`. Voir [docs/migration-richfaces.md](docs/migration-richfaces.md).

### Limites connues

- MyFaces 4.1.4 : `a4j:push` avec un canal de portée application échoue dès qu'une page abonnée a été
  fermée ; contournement `scope="session"` (documenté).
- MyFaces : `f:validateDoubleRange` refuse une valeur `BigDecimal` ; utiliser Bean Validation.
- Rendus dégradés et attributs ignorés : voir [docs/migration-richfaces.md](docs/migration-richfaces.md).

## 0.1.0

Première version : fondations (build Maven, DSFR 1.15.4 embarqué), composants DSFR de la phase 2, kit de
rendu `h:` (`dsfr-faces-html`), compatibilité RichFaces P1 (`dsfr-faces-richfaces-compat`), migration
facultative `dsfr:field` (`dsfr-faces-migrate`), tests e2e Playwright, publication sur GitHub Packages.
