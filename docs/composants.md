# Référence des composants

Espace de noms : `xmlns:dsfr="http://gouv.fr/dsfr-faces"`.

Les exemples de HTML généré supposent `jakarta.faces.SEPARATOR_CHAR` = `-` et un formulaire `id="form"`.

| Balise | Composant DSFR | Remplace |
|---|---|---|
| [`dsfr:head`](#dsfrhead) | CSS, icônes, favicons, JS | chargement des ressources et skins RichFaces |
| [`dsfr:inputText`](#dsfrinputtext) | Champ de saisie | `h:inputText` + `rich:message`, `rich:calendar` (`type="date"`) |
| [`dsfr:button`](#dsfrbutton) | Bouton | `h:commandButton`, `a4j:commandButton` (avec `f:ajax`) |
| [`dsfr:messages`](#dsfrmessages) | Alerte | `rich:messages`, `h:messages` |
| [`dsfr:message`](#dsfrmessage) | Messages de champ | `rich:message`, `h:message` |
| [`dsfr:field`](#dsfrfield) | Groupe de champ | structure `h:outputLabel` + champ + message existante |
| [`dsfr:inputTextarea`](#dsfrinputtextarea) | Zone de texte | `h:inputTextarea` |
| [`dsfr:inputSecret`](#dsfrinputsecret) | Mot de passe | `h:inputSecret` |
| [`dsfr:calendar`](#dsfrcalendar) | Champ date natif | `rich:calendar` |
| [`dsfr:selectOneMenu`](#dsfrselectonemenu) | Liste déroulante | `h:selectOneMenu`, `rich:select` |
| [`dsfr:selectOneRadio`](#dsfrselectoneradio-et-dsfrselectmanycheckbox) | Boutons radio (+ riches) | `h:selectOneRadio` |
| [`dsfr:selectManyCheckbox`](#dsfrselectoneradio-et-dsfrselectmanycheckbox) | Cases à cocher | `h:selectManyCheckbox` |
| [`dsfr:selectBooleanCheckbox`](#dsfrselectbooleancheckbox-et-dsfrtoggle) | Case à cocher | `h:selectBooleanCheckbox` |
| [`dsfr:toggle`](#dsfrselectbooleancheckbox-et-dsfrtoggle) | Interrupteur | — |
| [`dsfr:fieldset`](#dsfrfieldset) | Ensemble de champs | — |
| [`dsfr:commandLink`](#dsfrcommandlink) | Lien d'action | `h:commandLink`, `a4j:commandLink` |
| [`dsfr:dataTable`, `dsfr:column`](#dsfrdatatable-et-dsfrcolumn) | Tableau (tri) | `rich:dataTable`, `rich:column`, `h:dataTable` |
| [`dsfr:dataScroller`](#dsfrdatascroller) | Pagination | `rich:dataScroller` |
| [`dsfr:panel`](#dsfrpanel) | Carte sans lien | `rich:panel` |
| [`dsfr:accordion`, `dsfr:accordionItem`, `dsfr:collapsiblePanel`](#accordéons) | Accordéons | `rich:accordion`, `rich:accordionItem`, `rich:collapsiblePanel` |
| [`dsfr:tabPanel`, `dsfr:tab`](#dsfrtabpanel-et-dsfrtab) | Onglets | `rich:tabPanel`, `rich:tab` |
| [`dsfr:popupPanel`](#dsfrpopuppanel) | Modale | `rich:popupPanel` |
| [`dsfr:autocomplete`](#dsfrautocomplete) | Champ avec suggestions (`datalist`) | `rich:autocomplete` (rendu dégradé) |
| [`dsfr:togglePanel`, `dsfr:togglePanelItem`](#dsfrtogglepanel-et-dsfrtogglepanelitem) | Panneau à bascule (sans style DSFR) | `rich:togglePanel`, `rich:togglePanelItem` |
| [`dsfr:inputNumberSlider`](#dsfrinputnumberslider-et-dsfrinputnumberspinner) | Curseur | `rich:inputNumberSlider` |
| [`dsfr:inputNumberSpinner`](#dsfrinputnumberslider-et-dsfrinputnumberspinner) | Champ nombre | `rich:inputNumberSpinner` |
| [`dsfr:list`](#dsfrlist-et-dsfrdatagrid) | Liste HTML des lignes | `rich:list` |
| [`dsfr:dataGrid`](#dsfrlist-et-dsfrdatagrid) | Grille DSFR des lignes | `rich:dataGrid` |
| [`dsfr:progressBar`](#dsfrprogressbar) | Barre de progression (sans équivalent DSFR) | `rich:progressBar` |
| [`dsfr:notify`, `dsfr:notifyMessages`, `dsfr:notifyStack`](#notifications--dsfrnotify-dsfrnotifymessages-dsfrnotifystack) | Alertes en notifications (sans équivalent DSFR) | `rich:notify`, `rich:notifyMessages`, `rich:notifyStack` |
| [`dsfr:tooltip`](#dsfrtooltip) | Infobulle | `rich:tooltip` |
| [`dsfr:toolbar`, `dsfr:toolbarGroup`](#dsfrtoolbar-et-dsfrtoolbargroup) | Barre d'outils (sans équivalent DSFR) | `rich:toolbar`, `rich:toolbarGroup` |
| [`dsfr:dropDownMenu`, `dsfr:menuItem`, `dsfr:menuGroup`, `dsfr:menuSeparator`](#dsfrdropdownmenu-menu-déroulant-bêta) | Menu déroulant (DSFR **bêta**) | `rich:dropDownMenu`, `rich:menuItem`, `rich:menuGroup`, `rich:menuSeparator` |
| [`dsfr:panelMenu`, `dsfr:panelMenuGroup`, `dsfr:panelMenuItem`](#dsfrpanelmenu) | Menu latéral | `rich:panelMenu`, `rich:panelMenuGroup`, `rich:panelMenuItem` |
| [`dsfr:contextMenu`](#dsfrcontextmenu) | Menu contextuel (menu déroulant DSFR **bêta**) | `rich:contextMenu` |
| [`dsfr:editor`](#dsfreditor) | Zone de texte (rendu dégradé) | `rich:editor` |
| [`dsfr:inplaceInput`, `dsfr:inplaceSelect`](#dsfrinplaceinput-et-dsfrinplaceselect) | Champ, liste déroulante (toujours modifiables) | `rich:inplaceInput`, `rich:inplaceSelect` |
| [`dsfr:pickList`, `dsfr:orderingList`](#dsfrpicklist-et-dsfrorderinglist) | Listes de choix et liste ordonnée (sans équivalent DSFR) | `rich:pickList`, `rich:orderingList` |
| [`dsfr:fileUpload`](#dsfrfileupload) | Ajout de fichiers | `rich:fileUpload` |
| [`dsfr:graphValidator`](#dsfrgraphvalidator) | Validation d'un objet entier (Bean Validation) | `rich:graphValidator` |
| [`dsfr:tree`, `dsfr:treeNode`, `dsfr:treeModelAdaptor`, `dsfr:treeModelRecursiveAdaptor`](#dsfrtree) | Arbre (listes imbriquées dépliables, sans équivalent DSFR) | `rich:tree` et ses balises |
| [`dsfr:columnGroup`, `dsfr:collapsibleSubTable`, `dsfr:collapsibleSubTableToggler`](#en-têtes-groupés-et-sous-tableaux) | En-têtes groupés, colonnes groupées dans le corps, sous-tableaux repliables | `rich:columnGroup`, `rich:collapsibleSubTable`, `rich:collapsibleSubTableToggler` |
| [`dsfr:dragSource`, `dsfr:dropTarget`, `dsfr:dragIndicator`](#glisser-déposer--dsfrdragsource-dsfrdroptarget-dsfrdragindicator) | Glisser-déposer, avec alternative au clavier | `rich:dragSource`, `rich:dropTarget`, `rich:dragIndicator` |
| [`dsfr:chart` et ses parties](#dsfrchart) | Tableau de données (rendu dégradé) | `rich:chart`, `rich:chartSeries`, `rich:chartPoint`, `rich:chartXAxis`, `rich:chartYAxis`, `rich:chartLegend` |
| [`dsfr:hotKey`](#dsfrhotkey) | Raccourci clavier | `rich:hotKey` |
| [`dsfr:skiplinks`](#dsfrskiplinks) | Liens d'évitement | — |
| [`dsfr:header`, `dsfr:navigation`](#dsfrheader) | En-tête, navigation principale (sous-menus) | — |
| [`dsfr:breadcrumb`](#dsfrbreadcrumb) | Fil d'Ariane | — |
| [`dsfr:footer`](#dsfrfooter) | Pied de page | — |
| [`dsfr:link`](#dsfrlink) | Lien (GET) | `h:link`, `h:outputLink` |

Les balises `rich:` et `a4j:` des pages migrées sont décrites dans
[migration-richfaces.md](migration-richfaces.md#module-de-compatibilité-dsfr-faces-richfaces-compat).

---

## `dsfr:head`

À placer dans `<h:head>`. Composant sans état, qui se rend lui-même.

| Attribut | Défaut | Description |
|---|---|---|
| `scheme` | `system` | `system`, `light`, `dark`. Vide : vous gérez `data-fr-scheme` sur `<html>` vous-même (utile avec une CSP stricte, car sinon un petit script en ligne est émis). |
| `icons` | `true` | Charge les classes utilitaires d'icônes `fr-icon-*` (`utility/icons/icons.min.css`). |
| `favicon` | `true` | Favicons et manifeste web du DSFR. |
| `themeColor` | `#000091` | Balise `<meta name="theme-color">`. |

Scripts : `dsfr.module.min.js` (`type="module"`, donc différé) et le repli `nomodule defer`
(`legacy.nomodule.min.js`, `dsfr.nomodule.min.js`). Ils peuvent donc rester dans le `<head>`.
Toutes les URL portent `?v={version DSFR}` pour le cache.

---

## `dsfr:inputText`

Champ de saisie complet : groupe, libellé, aide, champ et zone de messages. Étend `UIInput` : prend en
charge les convertisseurs, les validateurs, `required`, `f:ajax`, les `valueChangeListener` et les
attributs pass-through.

| Attribut | Défaut | Description |
|---|---|---|
| `label` | (obligatoire) | Libellé. Sert aussi de `{0}` dans les messages de validation Faces. |
| `hint` | | Texte d'aide (`fr-hint-text`) affiché dans le libellé. |
| `type` | `text` | `email`, `tel`, `url`, `number`, `date`, `search`, `password`… La valeur d'un `password` n'est jamais réaffichée. |
| `value`, `required`, `converter`, `validator`, `valueChangeListener`, `immediate` | | Comme `h:inputText`. |
| `requiredMessage`, `converterMessage`, `validatorMessage` | | Messages personnalisés. |
| `placeholder`, `autocomplete`, `inputmode`, `maxlength` | | Attributs HTML. `autocomplete` est exigé par le RGAA (11.13) sur les données personnelles. |
| `disabled`, `readonly` | `false` | Un champ désactivé ou en lecture seule n'est pas décodé. |
| `styleClass` | | Classes ajoutées au `<input>`. |

Événements `f:ajax` : `valueChange` (par défaut, déclenché sur `change`), `change`, `blur`, `focus`,
`input`, `keydown`, `keyup`, `click`.

La conversion est automatique selon le type de la propriété liée (`Integer`, `LocalDate`, énumérations…),
grâce aux convertisseurs par type de Faces.

HTML généré, en erreur :

```html
<div id="form-email" class="fr-input-group fr-input-group--error">
  <label class="fr-label" for="form-email-input">Adresse électronique *
    <span class="fr-hint-text">Format attendu : nom@domaine.fr</span></label>
  <input class="fr-input" id="form-email-input" name="form-email" type="email" value="x"
         aria-describedby="form-email-messages" aria-invalid="true" aria-required="true"
         autocomplete="email" onblur="mojarra.ab('form-email',event,'blur',0,'@this')">
  <div class="fr-messages-group" id="form-email-messages" aria-live="polite">
    <p class="fr-message fr-message--error" id="form-email-messages-0">Le format… est invalide.</p>
  </div>
</div>
```

États du groupe :
- `fr-input-group--error` si le composant est invalide ou porte un message d'erreur ;
- `fr-input-group--info` s'il ne porte que des messages d'information ;
- `fr-input-group--disabled` s'il est désactivé.

> Éviter `f:ajax event="keyup"` ou `input` avec `render="@this"` : remplacer le champ lui fait perdre le focus.

---

## `dsfr:button`

Bouton lié à une action. Étend `UICommand` : `action`, `actionListener`, `immediate`, `f:ajax`.

| Attribut | Défaut | Description |
|---|---|---|
| `value` | (obligatoire) | Libellé. |
| `action`, `actionListener`, `immediate` | | Comme `h:commandButton`. |
| `type` | `submit` | `submit`, `button`, `reset`. |
| `priority` | `primary` | `primary`, `secondary`, `tertiary`, `tertiary-no-outline`. |
| `size` | `md` | `sm`, `md`, `lg`. |
| `icon` | | Classe d'icône DSFR, p. ex. `fr-icon-send-plane-line`. |
| `iconPosition` | `left` | `left`, `right`, `only`. Avec `only`, le libellé sert de `title`. |
| `title`, `disabled`, `styleClass` | | |
| `onclick` | | JavaScript exécuté avant les comportements ajax ; s'il renvoie `false`, l'action est annulée (`return confirm('…')`). |

Événements `f:ajax` : `action` (par défaut, déclenché sur `click`), `click`, `focus`, `blur`.

```html
<button type="submit" id="form-send" name="form-send"
        class="fr-btn fr-icon-send-plane-line fr-btn--icon-left"
        onclick="mojarra.ab('form-send',event,'action','@form','@form');return false">Envoyer</button>
```

> Dans un `fr-btns-group`, c'est le **groupe** qui positionne les icônes : ajouter
> `fr-btns-group--icon-left` (ou `-right`) sur le groupe. Sinon, le DSFR réduit tout bouton avec icône
> à un bouton icône seule de 40 px.

---

## `dsfr:messages`

Messages Faces sous forme d'alertes DSFR. Étend `UIMessages`.

| Attribut | Défaut | Description |
|---|---|---|
| `globalOnly` | `false` | Uniquement les messages qui ne sont rattachés à aucun composant. |
| `for` | | Uniquement les messages du composant indiqué. |
| `showSummary` | `true` | Affiche le résumé. |
| `showDetail` | `false` | Affiche le détail. |
| `redisplay` | `true` | Réaffiche les messages déjà rendus ailleurs. |
| `titleTag` | `h3` | Balise du titre d'alerte (`h2` à `h6` ou `p`), pour respecter la hiérarchie des titres (RGAA 9.1). |
| `styleClass` | | Classes du conteneur. |
| `ajaxRendered` | `true` | Rafraîchi à chaque requête ajax, sans figurer dans `render` (comme `rich:messages`). |

- Le résumé et le détail sont différents : alerte avec titre (`fr-alert__title`) et paragraphe.
- Sinon : alerte compacte (`fr-alert--sm`).
- Sévérités : `INFO` donne `fr-alert--info`, `WARN` donne `fr-alert--warning`, `ERROR` et `FATAL`
  donnent `fr-alert--error`. Faces n'a pas de sévérité « succès ».
- `role="alert"` n'est ajouté que sur les réponses ajax : les lecteurs d'écran annoncent les nouveaux
  messages sans tout relire au chargement de la page.
- Le conteneur `<div id="…">` est toujours rendu, ce qui en fait une cible `render` valide même vide.

```html
<div id="form-msgs">
  <div class="fr-alert fr-alert--info" role="alert">
    <h2 class="fr-alert__title">Formulaire envoyé</h2>
    <p>Merci Dupont, nous vous répondrons…</p>
  </div>
</div>
```

---

## `dsfr:message`

Messages d'un seul composant, sous forme de messages DSFR en ligne. Étend `UIMessage`. Sert à côté d'un
champ qui n'est pas un composant DSFR (p. ex. `h:inputText`) : les champs `dsfr:` affichent déjà leurs
propres messages.

| Attribut | Défaut | Description |
|---|---|---|
| `for` | (obligatoire) | Identifiant du composant. Recherche à la RichFaces : relative, puis conteneurs de nommage englobants, puis toute la vue. |
| `redisplay` | `true` | Réaffiche les messages déjà rendus ailleurs. |
| `ajaxRendered` | `true` | Rafraîchi à chaque requête ajax, sans figurer dans `render` (comme `rich:message`). |
| `styleClass` | | Classes ajoutées à `fr-messages-group`. |

```html
<div class="fr-messages-group" id="signup-loginMessage" aria-live="polite">
  <p class="fr-message fr-message--error" id="signup-loginMessage-0">Identifiant : erreur de validation…</p>
</div>
```

Le conteneur est toujours rendu (zone `aria-live` présente avant l'arrivée des messages, cible `render`
valide).

---

## `ajaxRendered`

Tout composant dont l'attribut `ajaxRendered` vaut `true` est rafraîchi à chaque requête ajax, en plus des
zones indiquées par `render`. C'est le comportement par défaut de `dsfr:messages` et `dsfr:message`.
Il ne s'applique pas si la requête rafraîchit `@all`, si le composant est déjà dans une zone rafraîchie,
ou si la source de la requête porte `limitRender="true"` (`a4j:`).

---

## `dsfr:field`

Groupe DSFR (`fr-input-group`, ou `fr-select-group` pour une liste) **autour de composants standard
existants**, sans changer leurs identifiants. C'est la cible de la [migration facultative](migration-richfaces.md#migration-facultative--groupes-dsfr-avec-dsfrfield).
Pour une nouvelle page, préférer `dsfr:inputText`.

```xml
<dsfr:field id="loginField" hint="3 à 20 caractères">
  <h:outputLabel for="login" value="Identifiant"/>
  <h:inputText id="login" value="#{bean.login}" required="true"/>
  <h:message id="loginMessage" for="login"/>
</dsfr:field>
```

| Attribut | Défaut | Description |
|---|---|---|
| `hint` | | Aide affichée dans le libellé (`fr-hint-text`). Nécessite `dsfr-faces-html`. |
| `styleClass` | | Classes ajoutées au groupe. |

- **Champ du groupe :** le premier enfant `UIInput`. **Message :** l'enfant `h:message`, `rich:message` ou
  `dsfr:message` dont le `for` désigne ce champ.
- **État :** `fr-input-group--error` si le champ est invalide ou a un message d'erreur, `--disabled` s'il
  est désactivé.
- **Avec `dsfr-faces-html`** (tiré par `dsfr-faces-richfaces-compat`) :
  - le libellé reçoit ` *` si le champ est obligatoire, puis l'aide ;
  - le champ reçoit `aria-required="true"` et `aria-describedby` vers le message.
- **Ajax :** rafraîchi automatiquement par toute requête ajax qui exécute son champ (sa valeur soumise est
  réaffichée, rien n'est perdu), sauf pour les événements de frappe envoyés par le champ lui-même.

```html
<div id="request-emailField" class="fr-input-group fr-input-group--error">
  <label for="request-email" class="fr-label">Adresse électronique *</label>
  <input id="request-email" type="text" name="request-email" value="x" class="fr-input"
         aria-invalid="true" aria-required="true" aria-describedby="request-emailMessage" onblur="…">
  <div class="fr-messages-group" id="request-emailMessage" aria-live="polite">
    <p class="fr-message fr-message--error" id="request-emailMessage-0">Le format…</p>
  </div>
</div>
```

---

## Champs : principe commun

`dsfr:inputTextarea`, `dsfr:inputSecret`, `dsfr:calendar` et `dsfr:selectOneMenu` suivent la même règle :

- **avec `label`** : groupe DSFR complet (`fr-input-group` ou `fr-select-group`). Comme pour
  `dsfr:inputText`, l'enveloppe porte l'identifiant client et le champ est `{id}-input`. L'enveloppe
  contient le libellé (avec `*` et `hint`), les messages, `aria-describedby`, `aria-invalid` et
  `aria-required`.
- **sans `label`** : le champ seul porte l'identifiant client. Un `h:outputLabel for`, un `h:message` ou un
  `dsfr:field` existants restent valides. C'est le cas des pages RichFaces migrées (`rich:calendar`,
  `rich:select`).

Attributs communs : `value`, `required` et les messages, `converter`, `validator`, `immediate`, `label`,
`hint`, `disabled`, `readonly`, `title`, `styleClass`. Ils acceptent `f:ajax` / `a4j:ajax` (`valueChange`
par défaut, émis sur `change`).

## `dsfr:inputTextarea`

`<textarea class="fr-input">`. Attributs : `rows`, `placeholder`, `maxlength`.

## `dsfr:inputSecret`

Composant « Mot de passe » du DSFR (`fr-password`), avec la case « Afficher » gérée par le script du DSFR.

- `autocomplete` : `current-password` ou `new-password`.
- La valeur n'est pas réaffichée, sauf avec `redisplay="true"`.

## `dsfr:calendar`

Champ date natif (`input type="date"`) : le navigateur affiche la date dans sa langue et envoie toujours
`yyyy-MM-dd`.

| Type de la valeur | Conversion |
|---|---|
| `LocalDate` | directe |
| `LocalDateTime` | début de journée |
| `java.util.Date` | début de journée dans `timeZone` (par défaut, le fuseau du serveur) |
| `String` | formatée avec `datePattern`, ISO sinon |

- `min` et `max` sont au format `yyyy-MM-dd`.
- Un convertisseur explicite est prioritaire, mais il reçoit alors la valeur ISO.
- Attributs RichFaces sans objet (`popup`, `enableManualInput`, `locale`) : ignorés.

## `dsfr:selectOneMenu`

`<select class="fr-select">`, options issues de `f:selectItem` et `f:selectItems` (objets `SelectItem`,
tableaux, collections, `Map` libellé → valeur, objets avec `var` / `itemValue` / `itemLabel`), groupes en
`optgroup`.

- `placeholder` (ou `defaultLabel` de `rich:select`) ajoute une première option vide, désactivée si le
  champ est obligatoire, comme dans les exemples du DSFR.

## `dsfr:selectOneRadio` et `dsfr:selectManyCheckbox`

Ensemble de champs DSFR (`fr-fieldset`) :

- `label` devient la légende, et chaque élément devient un `fr-radio-group` ou un `fr-checkbox-group` ;
- la description d'un élément (`itemDescription`) est affichée comme aide ;
- l'ensemble porte l'identifiant client ; en erreur, il passe en `fr-fieldset--error` avec les messages
  en dessous.

| Attribut | Description |
|---|---|
| `inline` | Éléments sur une ligne (`fr-fieldset__element--inline`). |
| `rich` (radio) | Boutons radio riches : la description de l'élément est l'URL d'un pictogramme DSFR (svg). |

Valeur de `dsfr:selectManyCheckbox` : tableau, `List`, `Set` ou `SortedSet`. Les éléments sont convertis
selon le type du tableau ou des valeurs des éléments. Un bouton radio obligatoire sans choix est bien en
erreur.

## `dsfr:selectBooleanCheckbox` et `dsfr:toggle`

Valeur booléenne.

- `dsfr:selectBooleanCheckbox` : `fr-checkbox-group`, avec `size="sm"` pour la petite case.
- `dsfr:toggle` : interrupteur (`fr-toggle`).
  - `checkedLabel` / `uncheckedLabel` : par défaut « Activé » / « Désactivé ».
  - `labelLeft` : libellé à gauche.

## `dsfr:fieldset`

`fr-fieldset` avec `legend` (ou facette `legend`) et `hint`. Chaque enfant est placé dans un
`fr-fieldset__element` (`inline` pour les aligner).

L'ensemble passe en erreur :
- si un champ qu'il contient est invalide ;
- ou si un message est rattaché à son identifiant (message d'erreur de groupe, ajouté par le bean).

## `dsfr:commandLink`

Lien d'action `a.fr-link` (`icon`, `iconPosition`, `size` `sm`/`lg`, `title`, `disabled`, `onclick`). Le
contenu est `value`, ou à défaut les enfants.

- **Avec `f:ajax`** (ou en `a4j:commandLink`) : requête ajax.
- **Sans** : le clic envoie le formulaire, avec les `f:param`.
- Les `f:param` enfants sont aussi envoyés en ajax (comme pour `dsfr:button`). Un paramètre avec l'attribut
  `noEscape="true"` a pour valeur une expression JavaScript, évaluée au clic (`DsfrFaces.params`).
- `onclick` est exécuté d'abord ; s'il renvoie `false`, l'action est annulée.

Le DSFR recommande un bouton pour les actions : le lien sert surtout à la compatibilité.

## `dsfr:dataTable` et `dsfr:column`

Tableau DSFR (`fr-table` et ses conteneurs) :

| Attribut | Description |
|---|---|
| `value`, `var`, `rows`, `first` | Comme `h:dataTable`. |
| `caption` (ou facette `caption` / `header`) | Titre du tableau (`caption`). La facette `header` de RichFaces devient le titre. |
| `size` | `sm`, `md`, `lg`. |
| `bordered`, `noScroll` | Variantes du DSFR. |
| `rowClasses`, `columnClasses` | Listes séparées par des virgules, appliquées en boucle. |
| `noDataLabel` (ou facette `noData`) | Ligne affichée quand il n'y a pas de données. |

Colonnes : facettes `header` et `footer`, `styleClass`, `headerClass`.

**Tri**, comme le tri intégré de RichFaces :

- `sortBy="#{c.nom}"` rend la colonne triable : un bouton « Trier » apparaît dans l'en-tête, avec
  `aria-sort`.
- Chaque clic alterne l'ordre croissant et décroissant. Il désactive le tri des autres colonnes et revient à
  la première page.
- Le tri est fait en ajax : le tableau et ses `dsfr:dataScroller` sont rafraîchis. Les lignes changeant
  d'ordre, la requête de tri ne valide ni n'enregistre les champs du tableau : le tableau est rendu à
  nouveau depuis le modèle (une saisie non enregistrée est perdue).
- Les chaînes sont comparées selon la langue de la vue (« Écully » se range avec les E).
- `sortOrder` (`ascending`, `descending`, `unsorted`) peut être lié au modèle (chaîne ou enum).
- Le tri porte sur une copie des lignes, dans un ordre stable d'une requête à l'autre : les actions dans
  les lignes visent bien la ligne affichée.

Le tableau doit être dans un formulaire. Avec `dsfr-faces-html`, `h:dataTable` est rendu de la même façon,
sans tri.

## `dsfr:dataScroller`

Pagination DSFR (`fr-pagination`) du tableau désigné par `for`. Le tableau peut se trouver ailleurs dans la
vue : il est recherché comme dans RichFaces. Sans `for`, c'est le tableau, la liste ou la grille qui contient
la pagination (par exemple dans la facette `footer` d'un `dsfr:dataGrid`).

- Les liens « Première page », « Page précédente », numéros, « Page suivante » et « Dernière page » envoient
  une requête ajax qui rafraîchit le tableau et la pagination.
- `maxPages` : nombre de numéros affichés, 10 par défaut.
- `boundaryControls` et `stepControls` : `hide` masque les liens de bout et de pas.
- `page` : expression du numéro de page courant, mise à jour.

## `dsfr:panel`

Carte DSFR sans lien (`fr-card fr-card--no-arrow`) :

- titre `header` ou facette `header`, dans un `h3` (`headerTag` pour un autre niveau) ;
- contenu dans `fr-card__desc` (`bodyClass`).

## Accordéons

- **`dsfr:accordion`** : groupe d'accordéons (`fr-accordions-group`), un seul ouvert à la fois.
  - `activeItem` : nom de l'élément ouvert.
  - L'élément ouvert est gardé d'une requête à l'autre par un champ caché, et écrit dans l'expression de
    `activeItem` si elle est modifiable.
- **`dsfr:accordionItem`** :
  - `header` ou facette `header` ;
  - `name` : par défaut l'id ;
  - `headingTag` : par défaut `h3` ;
  - `disabled`.
- **`dsfr:collapsiblePanel`** : un accordéon seul ; son état (`expanded`) est gardé de la même façon.

Le changement d'élément se fait côté client, par le script du DSFR. `switchType` est accepté et ignoré.

## `dsfr:tabPanel` et `dsfr:tab`

Onglets DSFR (`fr-tabs`). Chaque `dsfr:tab` (`header` ou facette `header`, `name`, `icon`, `disabled`)
rend son panneau, qui porte son identifiant client.

| `switchType` | Comportement |
|---|---|
| `ajax` (défaut, comme RichFaces) | Seul l'onglet actif est rendu et traité. Un clic recharge les onglets en ajax, sans valider l'onglet quitté. |
| `server` | Idem, par un envoi complet du formulaire. |
| `client` | Tous les onglets sont rendus et traités ; le script du DSFR change d'onglet. |

`activeItem` (nom de l'onglet actif) est gardé d'une requête à l'autre et écrit dans son expression.
`label` est l'`aria-label` de la liste d'onglets (« Onglets » par défaut).

## `dsfr:popupPanel`

Modale DSFR (`dialog.fr-modal`) avec bouton « Fermer » :

| Attribut | Description |
|---|---|
| `header` (ou facette `header`) | Titre (`h1`, ou `titleTag`). |
| `size` | `sm`, `md` (défaut), `lg`. |
| `show` | Ouvre la modale à l'affichage, y compris après une mise à jour ajax (p. ex. `show="#{bean.selection != null}"`). |

Ouverture et fermeture en JavaScript :

```js
DsfrFaces.component('form-popup').show();   // et .hide()
```

Avec la couche de compatibilité, `#{rich:component('popup')}.show()` fonctionne aussi. Une modale ouverte
et rafraîchie par une requête ajax est rouverte automatiquement.

Les attributs RichFaces sans objet (`modal`, `autosized`, `width`, `height`, `domElementAttachment`) sont
ignorés.

## `dsfr:autocomplete`

Champ de saisie DSFR, avec les mêmes attributs que [`dsfr:inputText`](#dsfrinputtext), dont les suggestions
sont affichées par le navigateur à partir d'une `datalist` native. Le DSFR n'a pas de composant
d'autocomplétion : c'est le rendu dégradé de `rich:autocomplete`, avec un texte par suggestion.

```xml
<dsfr:autocomplete id="city" label="Commune" value="#{demande.commune}"
                   autocompleteMethod="#{communes.commencantPar}" minChars="2"/>
```

| Attribut | Rôle |
|---|---|
| `autocompleteMethod` | Méthode `Object methode(String prefixe)`, qui renvoie une collection ou un tableau |
| `autocompleteList` | Collection ou tableau de suggestions, à la place de la méthode. En mode ajax, la liste est filtrée sur le préfixe (début du texte, sans tenir compte de la casse) |
| `mode` | `client` : toutes les suggestions sont rendues avec la page (méthode appelée avec un préfixe vide). `cachedAjax` (par défaut) et `lazyClient` : une requête ajax pour chaque préfixe de `minChars` caractères, puis le navigateur filtre. `ajax` : une requête à chaque frappe |
| `minChars` | Nombre de caractères avant la première requête (1 par défaut) |
| `var`, `fetchValue` | Texte de chaque suggestion : `fetchValue` évalué avec l'élément dans `var`. À défaut, le convertisseur ou `toString()` de l'élément |

Les requêtes de suggestions décodent le champ, mais ne valident rien et ne mettent pas le modèle à jour.
Leur réponse ne met à jour que la `datalist` (`{id}-list`). Le champ porte `autocomplete="off"` (sauf
attribut `autocomplete`), pour que l'historique du navigateur ne masque pas les suggestions.

## `dsfr:togglePanel` et `dsfr:togglePanelItem`

Le panneau affiche un seul de ses éléments à la fois. Le DSFR n'a pas d'équivalent : il est rendu sans style
DSFR (classe `dsfr-faces-toggle-panel`). Tous les éléments sont rendus et l'élément affiché change dans le
navigateur : avec `rich:toggleControl` dans une page migrée, ou avec
`DsfrFaces.component(id).switchToItem('nom' | '@first' | '@prev' | '@next' | '@last')`.

| Attribut | Rôle |
|---|---|
| `activeItem` | Nom de l'élément affiché, le premier par défaut. Envoyé avec la requête suivante (champ caché `{id}-active`) et réécrit dans son expression |
| `cycledSwitching` | `@next` sur le dernier élément revient au premier, et `@prev` sur le premier va au dernier |
| `name` (élément) | Nom de l'élément, son `id` par défaut |

## `dsfr:inputNumberSlider` et `dsfr:inputNumberSpinner`

`dsfr:inputNumberSlider` rend le curseur du DSFR (`fr-range-group`, `input type="range"`), avec la valeur
au-dessus et les bornes en dessous ; `dsfr:inputNumberSpinner` rend un champ DSFR de type `number` (le
navigateur fournit les flèches). La valeur est convertie selon le type de l'expression (`Integer`, `Double`…).

| Attribut | Rôle |
|---|---|
| `label`, `hint` | Libellé et aide, comme les autres champs |
| `minValue`, `maxValue`, `step` | Bornes et pas : 0, 100 et 1 par défaut |
| `showBoundaryValues` (curseur) | Bornes sous le curseur, `true` par défaut |
| `size` (curseur) | `sm` : petit curseur |

Les attributs RichFaces `showInput`, `showArrows`, `showTooltip`, `enableManualInput` et `cycled` sont
acceptés et ignorés : le curseur DSFR affiche toujours sa valeur.

## `dsfr:list` et `dsfr:dataGrid`

Composants d'itération (`UIData`) dont les enfants forment le contenu de chaque ligne, comme `rich:list` et
`rich:dataGrid`. Chaque enfant reçoit un identifiant par ligne, et les champs ou liens placés dans une ligne
fonctionnent (décodage, validation et exécution partielle ligne par ligne).

- `dsfr:list` : `type="unordered"` (par défaut, `ul`), `ordered` (`ol`) ou `definitions` (`dl`, la facette
  `term` donnant le `dt`). `rows` / `first` pour paginer, `rowClasses`.
- `dsfr:dataGrid` : les lignes sont posées sur la grille DSFR (`fr-grid-row--gutters`), `columns` cellules par
  ligne à partir du point de rupture md, une par ligne en dessous. `elements` (ou `rows`) est la taille de la
  page ; facettes `header`, `footer` (où un `dsfr:dataScroller` sans `for` pagine la grille) et `noData`.
- `rowKeyVar` : variable de requête qui contient l'index de la ligne.

## `dsfr:progressBar`

Barre de progression (élément HTML `progress`), sans équivalent DSFR. Sous `minValue`, la facette `initial`
est affichée ; à partir de `maxValue`, la facette `finish` (ou `complete`) ; entre les deux, la barre et son
libellé (les enfants, ou l'attribut `label`).

- `mode="ajax"` (par défaut) : tant que `enabled` vaut `true` et que la barre n'est pas terminée, elle se
  rafraîchit toutes les `interval` ms (1000 par défaut) par une requête ajax, qui déclenche l'événement de
  comportement `begin` : `<a4j:ajax event="begin" listener="…"/>` dans la barre fait avancer le traitement.
  La barre doit se trouver dans un formulaire.
- `mode="client"` : la valeur change dans le navigateur, avec `DsfrFaces.component(id).setValue(v)` (aussi
  `getValue()`, `enable()`, `disable()`). Dans `label`, `{value}`, `{minValue}` et `{maxValue}` sont
  remplacés.

## Notifications : `dsfr:notify`, `dsfr:notifyMessages`, `dsfr:notifyStack`

Alertes DSFR affichées par-dessus la page, dans une pile fixée à l'écran (en haut à droite par défaut). Le
DSFR n'a pas de notification : la pile est mise en forme par `dsfr-faces.css`.

- `dsfr:notify` : une notification (`summary`, `detail`, `severity`) à chaque rendu du composant, au
  chargement de la page et à chaque requête ajax qui le rafraîchit.
- `dsfr:notifyMessages` : une notification par message Faces, de la sévérité du message. `ajaxRendered` par
  défaut ; `globalOnly`, `for`, `showSummary`, `showDetail` comme `h:messages`.
- `dsfr:notifyStack` : `position` (`topRight`, `topLeft`, `bottomRight`, `bottomLeft`), `direction`
  (`vertical`, `horizontal`), `method` (`first` : les nouvelles en tête ; `last`). Les notifications la
  désignent par `stack="id"`, ou y sont imbriquées.

Attributs communs : `stayTime` (ms, 8000 par défaut), `sticky` (pas de fermeture automatique),
`showCloseButton` (`true` par défaut), `escape` (`false` : textes écrits en HTML). `nonblocking`,
`nonblockingOpacity` et `showShadow` sont acceptés et ignorés. La pile est une région `aria-live="polite"`.

## `dsfr:tooltip`

Infobulle DSFR (`fr-tooltip`) de l'élément qui la contient dans la page, ou du composant `target`. Elle
s'affiche au survol et au focus : `dsfr-faces.js` ajoute `aria-describedby` à la cible, le JavaScript du
DSFR fait le reste. Contenu : les enfants, ou `value`. `layout="block"` rend un `div` au lieu d'un `span`.
`mode="ajax"` est rendu comme `client` (contenu écrit avec la page) ; `showEvent`, `followMouse`,
`showDelay`… sont acceptés et ignorés.

## `dsfr:toolbar` et `dsfr:toolbarGroup`

Barre horizontale de boutons, liens, menus ou champs, sans équivalent DSFR (mise en forme par
`dsfr-faces.css`). `location="right"` pousse un groupe à droite. `height` et `itemSeparator` sont acceptés
et ignorés.

## `dsfr:dropDownMenu` (menu déroulant, bêta)

Le menu déroulant est un composant **bêta** du DSFR : sa maquette est publiée (Figma), mais le DSFR ne
fournit pas encore de code. Le balisage et les styles sont donc ceux de dsfr-faces, d'après la maquette :
bouton tertiaire sans bordure avec chevron (fond bleu clair une fois ouvert), liste par-dessus la page,
éléments en petits boutons tertiaires séparés par un filet. Ils seront remplacés par ceux du DSFR à sa
sortie.

```xml
<dsfr:dropDownMenu label="Fichier" icon="fr-icon-file-line" mode="ajax">
    <dsfr:menuItem label="Nouveau" icon="fr-icon-add-line" action="#{doc.nouveau}"/>
    <dsfr:menuGroup label="Enregistrer sous…">
        <dsfr:menuItem label="Format PDF" action="#{doc.pdf}"/>
    </dsfr:menuGroup>
    <dsfr:menuSeparator/>
    <dsfr:menuItem label="Fermer" mode="server" action="#{doc.fermer}"/>
</dsfr:dropDownMenu>
```

- Le menu s'ouvre et se ferme avec le bouton (repli DSFR) ; Échap le ferme et rend le focus au bouton, un
  clic à l'extérieur ou sur un élément le ferme aussi.
- `dsfr:menuItem` est un `dsfr:commandLink` (`action`, `actionListener`, `f:param`, `onclick`, `disabled`).
  `mode` (de l'élément, sinon du menu) : `server` (par défaut) envoie le formulaire, `ajax` envoie une
  requête ajax (attributs RichFaces `render`, `execute`… dans une page migrée), `client` exécute seulement
  `onclick`. `icon` : seules les classes d'icônes DSFR (`fr-icon-…`) sont rendues.
- Le DSFR n'imbrique pas les menus : `dsfr:menuGroup` est rendu comme un libellé suivi de ses éléments.
- Recommandations du DSFR : moins de 8 éléments, pas de menu déroulant dans un formulaire de saisie
  (préférer une liste déroulante).

## `dsfr:panelMenu`

Menu latéral DSFR (`fr-sidemenu`) : `dsfr:panelMenuGroup` (groupes repliables, imbriqués sur trois niveaux
au plus) et `dsfr:panelMenuItem` (mêmes attributs que `dsfr:menuItem`, plus `name`, l'`id` par défaut).

- `activeItem` : nom de l'élément actif, marqué `aria-current="page"` ; ses groupes sont dépliés. Activer un
  élément (modes `server` et `ajax`) en fait l'élément actif, réécrit dans l'expression ; en ajax, le menu
  est rafraîchi.
- `label` : titre du menu. `mode` / `itemMode` : mode par défaut des éléments.
- Les groupes s'ouvrent et se ferment dans le navigateur (`groupMode` ignoré) ; `expanded="true"` déplie
  un groupe au chargement. Les attributs d'icônes RichFaces sont ignorés.

## `dsfr:contextMenu`

Menu ouvert par-dessus la page, au pointeur, sur un événement de sa cible : `target` (identifiant, recherche à
la RichFaces), le composant parent par défaut. `showEvent` vaut `contextmenu` par défaut : clic droit, touche
Menu ou Maj+F10. Mêmes éléments et même rendu que [`dsfr:dropDownMenu`](#dsfrdropdownmenu-menu-déroulant-bêta)
(composant **bêta** du DSFR), sans bouton déclencheur.

- À l'ouverture, le focus va sur le premier élément. Échap ferme le menu et rend le focus à l'élément qui
  l'avait ; un clic à l'extérieur ou sur un élément le ferme aussi.
- `mode` : mode par défaut des éléments (`server`, `ajax`, `client`).
- API JavaScript : `DsfrFaces.component(id).show(event)` (au pointeur de l'événement, sinon sous la cible) et
  `.hide()`.
- `attached`, `direction`, `jointPoint`, `hideDelay`… sont acceptés et ignorés.

## `dsfr:editor`

Le DSFR n'a pas d'éditeur de texte riche : `dsfr:editor` (`rich:editor`, CKEditor) est une zone de texte DSFR
(`textarea.fr-input`, 10 lignes par défaut), où la valeur HTML est modifiée telle quelle. Mêmes attributs que
`dsfr:inputTextarea` (`label`, `hint`, `rows`…). Événements de comportement : ceux des champs, plus `dirty`
(contenu modifié), envoyé à chaque saisie. La facette `config`, `toolbar`, `skin`, `lang`, `width` et
`height` sont acceptés et ignorés.

À vérifier après migration : la valeur reste du HTML saisi par l'utilisateur, à assainir côté serveur avant de
l'afficher avec `escape="false"`.

## `dsfr:inplaceInput` et `dsfr:inplaceSelect`

Le DSFR n'a pas d'édition sur place : un texte qui devient un champ au clic n'est ni visible comme champ ni
atteignable au clavier. `dsfr:inplaceInput` est donc un `dsfr:inputText` et `dsfr:inplaceSelect` un
`dsfr:selectOneMenu`, toujours modifiables. `defaultLabel` devient le texte indicatif (`placeholder`) du champ,
ou la première option vide de la liste ; sans `label`, il sert aussi de nom accessible au champ
(`aria-label`). `editEvent`, `showControls`, `saveOnBlur`, `saveOnSelect`, `openOnEdit`… sont acceptés et
ignorés.

## `dsfr:pickList` et `dsfr:orderingList`

Sans équivalent DSFR. Les listes sont des `select multiple` natifs (`fr-select`, accessibles au clavier et aux
lecteurs d'écran) avec des boutons DSFR secondaires ; `dsfr-faces.js` déplace les options et tient à jour la
valeur envoyée (champs cachés, dans l'ordre).

- `dsfr:pickList` (`UISelectMany`) : liste des éléments disponibles (`sourceCaption`), boutons Ajouter, Tout
  ajouter, Retirer, Tout retirer, liste des éléments choisis (`targetCaption`). Un double clic déplace aussi un
  élément. `orderable="true"` ajoute Premier, Monter, Descendre, Dernier. Éléments : `f:selectItems`. Valeur :
  les éléments choisis, dans l'ordre de la seconde liste (tableau, `List`, `Set`…, convertis comme
  `dsfr:selectManyCheckbox`).
- `dsfr:orderingList` : une liste des éléments de la valeur elle-même (`var`, `itemValue`, `itemLabel`), ou de
  `f:selectItems`, avec les boutons d'ordre ; la valeur est réécrite dans le nouvel ordre.
- Avec `var` et des enfants `rich:column`, le texte d'un élément est celui de ses colonnes, séparées par « – »
  (les images et la mise en forme des colonnes sont perdues).
- `label`, `hint` : titre du groupe ; `size` : nombre de lignes des listes (8 par défaut) ; textes des boutons :
  `addText`, `addAllText`, `removeText`, `removeAllText`, `upTopText`, `upText`, `downText`, `downBottomText`.
- `f:ajax` / `a4j:ajax` : l'événement par défaut (`valueChange`) part à chaque déplacement.
- `listWidth`, `listHeight`, `switchByClick`… sont acceptés et ignorés.

## `dsfr:fileUpload`

Ajout de fichiers du DSFR (`fr-upload-group`). Les fichiers choisis partent aussitôt par une requête ajax
multipart (`dsfr-faces.js` donne au formulaire l'encodage `multipart/form-data`) ; `fileUploadListener` est
appelé une fois par fichier, avec un `fr.gouv.dsfr.faces.event.FileUploadEvent`
(`getUploadedFile()` : `getName()`, `getContentType()`, `getSize()`, `getData()`, `getInputStream()`). Puis
les comportements de l'événement `uploadcomplete` s'exécutent (`<f:ajax event="uploadcomplete" render="…"/>`).

| Attribut | Rôle |
|---|---|
| `label` (ou `addLabel`), `hint` | « Ajouter des fichiers » et les formats acceptés par défaut |
| `acceptedTypes` | Extensions (`jpg` ou `.jpg`) ou types MIME, séparés par des virgules ; vérifiés dans le navigateur (attribut `accept`, `ontyperejected`) et sur le serveur |
| `maxFilesQuantity` | Nombre de fichiers, vérifié dans le navigateur |
| `maxFileSize` | Taille maximale en octets, vérifiée sur le serveur |
| `ontyperejected` | JavaScript exécuté quand un fichier a un autre format |

La servlet doit accepter les requêtes multipart : la `FacesServlet` standard porte `@MultipartConfig`. Le
contenu est lu en mémoire. `listHeight`, `immediateUpload`, `noDuplicate` et les libellés des boutons
RichFaces sont acceptés et ignorés.

## `dsfr:graphValidator`

Validation Bean Validation d'un objet entier (`value`), après celle des champs qu'il contient : contraintes
qui portent sur plusieurs champs (contrainte de classe, `@AssertTrue` sur un getter qui compare deux champs).

Une fois les champs valides, une copie de l'objet reçoit leurs nouvelles valeurs, puis elle est validée : le
modèle n'est mis à jour que si la copie est valide. La copie se fait par `clone()` public, sinon par une
nouvelle instance de la classe (constructeur sans argument) dont les propriétés lisibles et modifiables sont
recopiées ; pour un bean CDI, c'est la classe du bean, pas celle du proxy. Sans copie possible, l'objet est
validé après la mise à jour du modèle, comme le fait RichFaces.

Chaque violation est un message d'erreur pour l'identifiant client du composant (`dsfr:messages for="gv"`) ;
`summary` remplace son résumé. `groups` : classes de groupes, ou leurs noms séparés par des virgules. Il faut
une implémentation de Bean Validation (fournie par les serveurs Jakarta EE ; sur Tomcat, ajouter Hibernate
Validator) ; sans elle, un avertissement est journalisé et rien n'est validé.

## `dsfr:tree`

Le DSFR n'a pas d'arbre. `dsfr:tree` rend des listes imbriquées ; chaque nœud qui a des enfants a un bouton
(`aria-expanded`, `aria-controls`, nom accessible « Sous-éléments de … ») qui les affiche ou les masque, comme
les groupes du menu latéral DSFR. Les nœuds dépliés sont envoyés avec chaque requête et conservés.

```xml
<dsfr:tree value="#{bean.racines}" var="node" nodeType="#{node.type}" selectionType="ajax"
           selectionChangeListener="#{bean.selectionChanged}">
    <dsfr:treeNode type="pays">#{node.name}</dsfr:treeNode>
    <dsfr:treeNode type="commune">#{node.name} (#{node.population} habitants)</dsfr:treeNode>
</dsfr:tree>
```

- Modèle : `value` est un `javax.swing.tree.TreeNode` (ses enfants forment le premier niveau) ou une collection
  de `TreeNode`, comme dans RichFaces ; ou des enfants `dsfr:treeModelAdaptor` (`nodes`, évalué avec la
  variable de l'arbre positionnée sur le nœud parent) et `dsfr:treeModelRecursiveAdaptor` (`roots` au premier
  niveau, puis `nodes` à chaque niveau, avant les adaptateurs imbriqués).
- Contenu d'un nœud : le `dsfr:treeNode` dont le `type` vaut le `nodeType` du nœud, ou celui de son adaptateur.
  Sans correspondance, le nœud et ses enfants ne sont pas rendus, sauf avec `useDefaultNode` (facette
  `defaultNode`, sinon le texte de la donnée). Sans `nodeType`, le premier `dsfr:treeNode` (ou le texte).
- L'arbre est un `UIData` dont chaque nœud est une ligne, dans l'ordre du document : les composants d'un nœud
  ont un identifiant par nœud et fonctionnent. Clés de ligne : positions (`"0.2.1"`) ;
  `setRowKey(clé)` puis `getRowData()` donnent la donnée d'une clé, comme `AbstractTree` dans RichFaces.
- Sélection (`selectionType`) : `client` (par défaut : envoyée avec la requête suivante), `ajax` (requête qui
  rafraîchit l'arbre, ou les comportements de l'événement `selectionchange`), `server` (envoi du formulaire),
  `none`. Le nœud sélectionné est un lien marqué `aria-current="true"` ; `selectionChangeListener` reçoit un
  `fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent` (`getOldSelection()`, `getNewSelection()` : clés).
- Tout est rendu et le dépliage se fait dans le navigateur. Avec des écouteurs d'ouverture (`toggleListener`
  de l'arbre ou d'un `dsfr:treeNode`, `dsfr:treeToggleListener`), chaque ouverture ou fermeture les prévient
  aussitôt par une requête ajax, sauf `toggleType="client"` (voir [Écouteurs](#écouteurs)). Icônes RichFaces
  ignorées.

## Écouteurs

Comme dans RichFaces, les changements d'état des panneaux et des arbres peuvent être suivis côté serveur, par
un attribut (expression de méthode, avec l'événement ou sans argument) ou par une balise enfant :

| Composant | Attribut | Balise | Événement (`fr.gouv.dsfr.faces.event`) |
|---|---|---|---|
| `dsfr:tabPanel`, `dsfr:togglePanel`, `dsfr:accordion` | `itemChangeListener` | `dsfr:itemChangeListener` | `ItemChangeEvent` : `getOldItemName()`, `getNewItemName()`, `getOldItem()`, `getNewItem()` |
| `dsfr:collapsiblePanel` | `toggleListener` | `dsfr:panelToggleListener` | `PanelToggleEvent` : `getExpanded()` |
| `dsfr:tree`, `dsfr:treeNode` | `toggleListener` | `dsfr:treeToggleListener` | `TreeToggleEvent` : `getRowKey()`, `isExpanded()`, `isCollapsed()` ; la ligne du nœud est courante (`getRowData()`) |
| `dsfr:tree` | `selectionChangeListener` | `dsfr:treeSelectionChangeListener` | `TreeSelectionChangeEvent` |

```xml
<dsfr:accordion id="faq" itemChangeListener="#{bean.questionChanged}">
    <dsfr:itemChangeListener type="fr.exemple.QuestionLogger"/>  <!-- implémente ItemChangeListener -->
    …
</dsfr:accordion>
```

- Balises : `listener` (expression de méthode), `type` (classe qui implémente `ItemChangeListener`,
  `PanelToggleListener`, `TreeToggleListener` ou `TreeSelectionChangeListener`, instanciée une fois) ou
  `binding` (instance ; reçoit celle créée par `type` si elle vaut `null`).
- Moment : après la mise à jour du modèle, ou après Apply Request Values si le composant est `immediate`.
- Les onglets en mode `ajax` ou `server` envoient déjà une requête à chaque changement. Le panneau à bascule,
  l'accordéon, le panneau repliable et l'arbre changent dans le navigateur. Quand ils ont des écouteurs, une
  requête ajax de **notification** les prévient aussitôt, comme le `switchType` / `toggleType` ajax par
  défaut de RichFaces. Elle ne fait que décoder le composant : ses champs ne sont ni validés ni recopiés dans
  le modèle. Elle rafraîchit `render` (identifiants) et les composants `ajaxRendered` (messages,
  `a4j:outputPanel ajaxRendered="true"`). Avec `switchType="client"` (ou `toggleType="client"`), pas de
  notification : les événements partent avec la requête suivante.

## En-têtes groupés et sous-tableaux

Dans un `dsfr:dataTable` :

- `dsfr:columnGroup` dans la facette `header` (ou `footer`) : lignes d'en-tête dont les cellules sont ses
  colonnes (`colspan`, `rowspan` ; `breakRowBefore="true"` commence une nouvelle ligne). Les cellules qui
  couvrent plusieurs colonnes ont `scope="colgroup"`. La facette n'est alors plus le titre du tableau.
- `colspan` et `rowspan` sur une colonne du corps.
- `dsfr:columnGroup` enfant du tableau (colonnes groupées dans le corps, comme RichFaces) : chaque
  enregistrement est rendu sur plusieurs lignes `tr`. Les colonnes du tableau forment la première ligne ;
  chaque groupe forme une ligne à lui ; `breakRowBefore="true"` sur une colonne commence une nouvelle ligne.
  Les en-têtes et les pieds suivent la même disposition (une ligne d'en-tête par ligne qui a des en-têtes,
  `rowspan` ajusté). Les colonnes d'un groupe fonctionnent comme les autres : champs traités ligne par ligne,
  ajax, tri. `styleClass` et `rowClass` du groupe : classes de ses lignes ; `columnClasses` : de ses cellules.

  ```xml
  <dsfr:dataTable var="c" value="#{bean.communes}">
      <dsfr:column rowspan="2"><f:facet name="header">Commune</f:facet>#{c.nom}</dsfr:column>
      <dsfr:column><f:facet name="header">Département</f:facet>#{c.departement}</dsfr:column>
      <dsfr:columnGroup>
          <dsfr:column><f:facet name="header">Population</f:facet>#{c.population}</dsfr:column>
      </dsfr:columnGroup>
  </dsfr:dataTable>
  ```
- `dsfr:collapsibleSubTable` (`value`, `var`, `rows`, colonnes) : lignes rendues après chaque ligne du
  tableau, puis une ligne des pieds de ses colonnes et une ligne de sa facette `footer`. `expanded="false"` :
  masquées au chargement. Les composants d'un sous-tableau fonctionnent comme ceux du tableau : un
  identifiant par ligne du tableau et du sous-tableau (`form-table-1-sub-2-montant`), décodés, validés et
  recopiés dans le modèle ligne par ligne (après les colonnes de la ligne du tableau), visités par les
  requêtes ajax (`execute="@this"` dans une ligne). Les lignes masquées sont envoyées aussi.
- `dsfr:collapsibleSubTableToggler for="…"` dans une colonne : bouton icône DSFR (`aria-expanded`,
  `aria-controls`, nom accessible `label`, « Détail » par défaut) qui masque ou affiche les lignes du
  sous-tableau de sa ligne.

## Glisser-déposer : `dsfr:dragSource`, `dsfr:dropTarget`, `dsfr:dragIndicator`

- `dsfr:dragSource` rend déplaçable l'élément qui le contient : `type`, `dragValue` (évaluée sur le serveur au
  dépôt, dans sa ligne de tableau), `dragIndicator` (identifiant d'un `dsfr:dragIndicator`, image du
  glissement).
- `dsfr:dropTarget` fait de l'élément qui le contient une zone de dépôt pour les types `acceptedTypes`
  (séparés par des virgules ou des espaces ; `@all` ; vide : tous ; `@none`). Pendant un glissement, les
  zones qui acceptent l'élément sont entourées. Un dépôt envoie une requête ajax : `dropListener`
  (`void m(fr.gouv.dsfr.faces.event.DropEvent)` : `getDragValue()`, `getDropValue()`, `getDragType()`),
  `render`, `execute`, `oncomplete`, `immediate`.
- **Alternative au clavier** (RGAA) : l'élément déplaçable reçoit le focus (`tabindex="0"`) et une
  description ; Entrée ou Espace ouvre la liste des zones qui l'acceptent (« Déposer dans : … », nom tiré de
  l'attribut `label` de la zone, sinon de son premier titre ou de celui de la carte qui la contient). Échap
  la ferme.

## `dsfr:chart`

Le cœur du DSFR n'a pas de graphique : `dsfr:chart` (`rich:chart`) rend un **tableau DSFR des données**, ce
qui reste l'alternative accessible attendue pour un graphique. Une ligne par valeur de x, une colonne par
série (`label`) ; titre : `title`, suivi du libellé de `dsfr:chartYAxis` ; en-tête de la première colonne :
libellé de `dsfr:chartXAxis`. Les séries et les points peuvent venir d'un `a4j:repeat` / `ui:repeat` ; une
série peut aussi donner ses points par une map (`data`, x vers y). Les événements (`plotclick`…,
`plotClickListener`), `dsfr:chartLegend`, les types de série et les styles sont ignorés. Les graphiques du
DSFR existent dans un paquet à part (DSFR Chart, composants web) : une intégration reste possible plus tard.

## `dsfr:hotKey`

Raccourci clavier : `key` (modificateurs `ctrl`, `alt`, `shift`, `meta` et une touche, joints par `+` :
`ctrl+s`, `right`, `esc`, `f2`…) exécute `onkeydown` / `onkeyup` et les comportements de ces événements
(`keydown` par défaut : `f:ajax`, `a4j:ajax`, `rich:componentControl`). `selector` : seulement quand le focus
est dans un élément qui correspond (sélecteur CSS ; `#id` désigne un composant, recherche à la RichFaces).
`enabledInInput` (faux par défaut) : aussi dans les champs de saisie. `preventDefault` (vrai par défaut).
Les raccourcis ne doivent pas prendre les touches des technologies d'assistance : préférer des combinaisons
avec modificateurs.

## Mise en page : `dsfr:skiplinks`, `dsfr:header`, `dsfr:navigation`, `dsfr:breadcrumb`, `dsfr:footer`

Ce sont les composants de mise en page du DSFR, sans équivalent RichFaces. Les liens d'évitement, l'en-tête
et le pied de page sont exigés par le RGAA. Leur place naturelle est le gabarit Facelets (`ui:composition`)
de l'application. Démonstration : `layout.xhtml` dans le showcase.

Tous ces composants sont faits d'éléments [`dsfr:link`](#dsfrlink), auxquels chacun applique son propre
style. Les liens doivent être des enfants directs du conteneur. Pour une liste dynamique, utilisez
`c:forEach`, qui crée de vrais composants : `ui:repeat` ne convient pas ici.

```xml
<h:body>
  <dsfr:skiplinks/>

  <dsfr:header id="header" serviceTitle="Nom du service" serviceTagline="Précisions sur l'organisation">
    <!-- liens d'outils (en haut à droite ; sur mobile, recopiés dans le menu par le JS du DSFR) -->
    <dsfr:link value="Contact" icon="fr-icon-mail-line" outcome="contact"/>

    <dsfr:navigation id="navigation">
      <dsfr:link value="Accueil" outcome="index"/>
      <dsfr:link value="Démarches">                       <!-- lien avec des liens = sous-menu -->
        <dsfr:link value="Nouvelle demande" outcome="demande"/>
        <dsfr:link value="Suivi" outcome="suivi"/>
      </dsfr:link>
    </dsfr:navigation>

    <f:facet name="search">
      <h:form id="search" styleClass="fr-search-bar" p:role="search">  <!-- xmlns:p="jakarta.faces.passthrough" -->
        <h:outputLabel for="q" styleClass="fr-label" value="Rechercher"/>
        <h:inputText id="q" type="search" styleClass="fr-input" value="#{recherche.texte}"/>
        <dsfr:button id="go" value="Rechercher" title="Rechercher" action="#{recherche.chercher}"/>
      </h:form>
    </f:facet>
  </dsfr:header>

  <main id="content" class="fr-container" role="main">
    <dsfr:breadcrumb>
      <dsfr:link value="Accueil" outcome="index"/>
      <dsfr:link value="Suivi de ma demande"/>             <!-- dernier = page courante -->
    </dsfr:breadcrumb>
    …
  </main>

  <dsfr:footer id="footer" description="Présentation du service.">
    <dsfr:link value="Accessibilité : partiellement conforme" outcome="accessibilite"/>
    <dsfr:link value="Mentions légales" outcome="mentions-legales"/>
  </dsfr:footer>
</h:body>
```

**Page courante.** Dans la navigation, les liens d'outils et le pied de page, un lien reçoit
`aria-current="page"` quand son `outcome` mène à la vue affichée. Le bouton d'un sous-menu reçoit
`aria-current="true"` quand l'un de ses liens est la page courante. L'attribut `current` force ce
comportement dans un sens ou dans l'autre.

**Pages migrées.** Après le `sed`, le préfixe `dsfr` désigne l'URI RichFaces (`xmlns:dsfr="http://richfaces.org/rich"`).
Ces balises y sont donc aussi déclarées, comme `dsfr:field` : `dsfr:header`, `dsfr:footer`… s'ajoutent
directement aux gabarits migrés (démonstration : `layout-migre.xhtml`).

### `dsfr:link`

Lien GET, l'équivalent de `h:link`. Seul, il produit un `a.fr-link`.

| Attribut | Rôle |
|---|---|
| `value` | Texte |
| `href` | URL, écrite telle quelle |
| `outcome` | Vue ou règle de navigation, résolue comme pour `h:link`. Les `f:param` enfants deviennent des paramètres de l'URL. `includeViewParams` |
| `fragment` | Ajouté à l'URL (`#…`) |
| `icon`, `iconPosition` | Icône DSFR (`fr-icon-…`), à gauche par défaut ou à droite (`right`) |
| `target` | `_blank` ajoute `rel="noopener"` et, sans `title`, le titre DSFR « libellé - nouvelle fenêtre » |
| `title`, `styleClass` | |
| `current` | Page courante (`aria-current`). Par défaut, calculé à partir de l'`outcome` dans les conteneurs ; jamais calculé pour un lien seul |

Un `outcome` sans règle de navigation donne `href="#"`, avec un avertissement dans le journal.

### `dsfr:skiplinks`

Liens d'évitement `div.fr-skiplinks`, à placer en premier dans le `body`. Sans enfant, il crée lui-même
les liens à partir de ce qu'il trouve dans la vue :
- Contenu → `#content` (attribut `content` pour un autre id) ;
- Menu → le `dsfr:navigation` ;
- Recherche → la facette `search` du `dsfr:header` ;
- Pied de page → le `dsfr:footer`.

Pour d'autres liens, placez des `dsfr:link` enfants. `label` vaut « Accès rapide » par défaut.

### `dsfr:header`

En-tête `header.fr-header` :

| Attribut, enfant, facette | Rôle |
|---|---|
| `logo` | Texte du bloc Marque, avec des lignes séparées par un saut de ligne (`&#10;`) ou `\n`. Par défaut « République\nFrançaise » |
| `serviceTitle`, `serviceTagline` | Nom du site et précisions |
| `homeHref`, `homeTitle` | Lien d'accueil : par défaut la racine de l'application et « Accueil - service - logo » |
| `operatorSrc`, `operatorAlt`, `operatorStyle` | Logo de l'opérateur (`alt` obligatoire : le texte visible dans l'image ; style par défaut `max-width:9.0625rem;`) |
| `dsfr:link` enfants | Liens d'outils (`fr-btns-group`), avec une icône facultative |
| `dsfr:navigation` enfant | Navigation principale, dans le menu, qui devient une modale sur mobile |
| facette `search` | Recherche, dans une modale sur mobile. Le contenu est libre, typiquement un `h:form` de classe `fr-search-bar` (exemple ci-dessus). Le bouton doit être un `<button>` (`dsfr:button`) et non un `<input>`, sans quoi la barre de recherche affiche le texte au lieu de l'icône |

Les boutons « Rechercher » et « Menu » pour mobile, ainsi que les modales, sont produits automatiquement.
Leurs ids sont `{id}-search` et `{id}-menu`.

Le lien d'accueil est placé sur le logo de l'opérateur s'il y en a un, sinon sur le nom du service, sinon
sur le bloc Marque. Grâce à `fr-enlarge-link`, tout le bloc est cliquable.

### `dsfr:navigation`

Navigation principale `nav.fr-nav`, dans un `dsfr:header` ou seule. Un `dsfr:link` qui contient d'autres
liens devient un sous-menu : un bouton `fr-nav__btn` qui ouvre une liste `fr-menu`, d'id `{id du lien}-menu`.
`label` vaut « Menu principal » par défaut.

### `dsfr:breadcrumb`

Fil d'Ariane `nav.fr-breadcrumb`. Le dernier `dsfr:link` est la page courante : il est rendu sans `href`,
avec `aria-current="page"`. Sur petit écran, la liste est repliée derrière le bouton « Voir le fil
d’Ariane » (`buttonLabel`). `label` vaut « vous êtes ici : » par défaut.

### `dsfr:footer`

Pied de page `footer.fr-footer` :

| Attribut, enfant, facette | Rôle |
|---|---|
| `logo`, `homeHref`, `homeTitle` | Comme pour `dsfr:header`. Titre par défaut : « Retour à l’accueil du site - logo » |
| `operatorSrc`, `operatorAlt`, `operatorStyle` | Logo de l'opérateur, qui porte alors le lien d'accueil |
| `description` (ou facette) | Texte de présentation |
| `govLinks` | Liens vers info.gouv.fr, service-public.gouv.fr, legifrance.gouv.fr et data.gouv.fr (`true` par défaut) |
| `dsfr:link` enfants | Liens du bas : accessibilité, mentions légales, données personnelles… |
| facette `copy` | Mention du bas. Sans facette, c'est la mention de la licence etalab-2.0, sauf avec `license="false"` |

Le bas du pied de page n'est pas rendu s'il n'a ni lien ni mention.

## API JavaScript

`dsfr:head` charge `dsfr-faces/dsfr-faces.js` :

| Appel | Composant |
|---|---|
| `DsfrFaces.component(id).show()` / `.hide()` | `dsfr:popupPanel` |
| `DsfrFaces.component(id).switchToItem(nom)` | `dsfr:tabPanel`, `dsfr:accordion`, `dsfr:togglePanel` ; `nom` peut aussi valoir `@first`, `@prev`, `@next` ou `@last` |
| `DsfrFaces.component(id).switchPanel()` | `dsfr:collapsiblePanel` |
| `DsfrFaces.component(id).setValue(v)` / `.getValue()` / `.enable()` / `.disable()` | `dsfr:progressBar` |
| `DsfrFaces.component(id).show(event)` / `.hide()` | `dsfr:contextMenu` |
| `DsfrFaces.component(id).add()` / `.addAll()` / `.remove()` / `.removeAll()` / `.up()` / `.down()` / `.upTop()` / `.downBottom()` | `dsfr:pickList` (les quatre derniers : aussi `dsfr:orderingList`) |
| `DsfrFaces.notify(id, render)` | Requête de notification d'un changement fait dans le navigateur (appelée par les composants qui ont des [écouteurs](#écouteurs)) |

La couche de compatibilité ajoute `RichFaces.component(id)`, qui délègue à `DsfrFaces.component(id)`.

