import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/menus.xhtml : page RichFaces d'origine migrée par le sed (phase 3, deuxième lot) :
// rich:toolbar, rich:toolbarGroup, rich:dropDownMenu, rich:menuItem, rich:menuGroup, rich:menuSeparator,
// rich:panelMenu, rich:panelMenuGroup, rich:panelMenuItem, rich:tooltip.
test.describe('menus RichFaces migrés (phase 3, lot 2)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/menus.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:toolbar : groupes, groupe à droite', async ({ page }) => {
    await expect(page.locator('#menus-bar')).toHaveClass('dsfr-faces-toolbar');
    await expect(page.locator('#menus-status')).toHaveClass(/dsfr-faces-toolbar__group--right/);
    await expect(page.locator('#menus-selection')).toHaveText('Choix : aucun');
  });

  test('rich:dropDownMenu mode ajax : ouverture, icône DSFR, élément en ajax', async ({ page }) => {
    const button = page.locator('#menus-file-button');
    await expect(button).toHaveText('Fichier');
    await expect(button).toHaveAttribute('aria-expanded', 'false');
    await expect(page.locator('#menus-new')).toBeHidden();
    await button.click();
    await expect(button).toHaveAttribute('aria-expanded', 'true');
    await expect(page.locator('#menus-new')).toBeVisible();
    // DSFR dropdown menu (beta): small tertiary buttons without outline
    await expect(page.locator('#menus-new')).toHaveClass(
      'fr-btn fr-btn--tertiary-no-outline fr-btn--sm dsfr-faces-dropdown__item fr-icon-add-line fr-btn--icon-left');
    await expect(page.locator('#menus-open')).toHaveClass(
      'fr-btn fr-btn--tertiary-no-outline fr-btn--sm dsfr-faces-dropdown__item'); // image path ignored
    await expect(page.locator('#menus-file-menu .dsfr-faces-dropdown__separator')).toHaveCount(1);
    await markWindow(page);
    await page.locator('#menus-new').click();
    await expect(page.locator('#menus-selection')).toHaveText('Choix : Nouveau');
    await expect(button).toHaveAttribute('aria-expanded', 'false'); // closed by the choice
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:dropDownMenu : fermeture par Échap (focus rendu au bouton) et par un clic à l’extérieur', async ({ page }) => {
    const button = page.locator('#menus-file-button');
    await button.click();
    await expect(page.locator('#menus-new')).toBeVisible();
    await page.locator('#menus-new').focus();
    await page.keyboard.press('Escape');
    await expect(button).toHaveAttribute('aria-expanded', 'false');
    await expect(button).toBeFocused();
    await button.click();
    await expect(button).toHaveAttribute('aria-expanded', 'true');
    await page.locator('h1').click();
    await expect(button).toHaveAttribute('aria-expanded', 'false');
    await expect(page.locator('#menus-new')).toBeHidden();
  });

  test('rich:menuGroup : libellé puis éléments du groupe, mode ajax hérité du menu', async ({ page }) => {
    await markWindow(page);
    await page.locator('#menus-file-button').click();
    await expect(page.locator('#menus-file-menu .dsfr-faces-dropdown__group-label')).toHaveText('Enregistrer sous…');
    await page.locator('#menus-savePdf').click();
    await expect(page.locator('#menus-selection')).toHaveText('Choix : PDF');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:menuItem mode server : envoi du formulaire', async ({ page }) => {
    await markWindow(page);
    await page.locator('#menus-file-button').click();
    await page.locator('#menus-close').click();
    await expect(page.locator('#menus-selection')).toHaveText('Choix : Fermer');
    expect(await isSameWindow(page)).toBe(false);
  });

  test('rich:dropDownMenu mode client : onclick seulement, aucune requête', async ({ page }) => {
    let requests = 0;
    page.on('request', (request) => {
      if (request.method() === 'POST') {
        requests++;
      }
    });
    await page.locator('#menus-help-button').click();
    await page.locator('#menus-about').click();
    await expect(page.locator('#aboutText')).toBeVisible();
    await page.waitForTimeout(300);
    expect(requests).toBe(0);
    await expect(page.locator('#menus-selection')).toHaveText('Choix : aucun');
  });

  test('rich:panelMenu : menu latéral DSFR, groupes imbriqués, élément actif en ajax', async ({ page }) => {
    const menu = page.locator('nav#menus-pm.fr-sidemenu');
    await expect(menu.locator(':scope > .fr-sidemenu__inner > .fr-collapse > .fr-sidemenu__list > li > .fr-sidemenu__btn'))
      .toHaveText(['Groupe 1', 'Groupe 2']);
    await expect(page.locator('#menus-i241')).toBeHidden();
    await markWindow(page);
    await menu.getByRole('button', { name: 'Groupe 2', exact: true }).click();
    await menu.getByRole('button', { name: 'Groupe 2.4' }).click();
    await page.locator('#menus-i241').click();
    await expect(page.locator('#menus-current')).toHaveText('Item_2_4_1 sélectionné');
    // the menu is re-rendered: active item and its groups
    await expect(page.locator('#menus-i241')).toHaveAttribute('aria-current', 'page');
    await expect(page.locator('#menus-i241')).toBeVisible();
    await expect(menu.getByRole('button', { name: 'Groupe 2', exact: true })).toHaveAttribute('aria-expanded', 'true');
    await expect(menu.locator('.fr-sidemenu__item--active')).toHaveCount(3);
    await expect(page.locator('#menus-i11')).not.toHaveAttribute('aria-current');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:tooltip : infobulle DSFR de l’élément parent et de target', async ({ page }) => {
    const tip = page.locator('#menus-tip');
    await expect(tip).toHaveClass(/fr-tooltip/);
    await expect(tip).toHaveAttribute('role', 'tooltip');
    await expect(page.locator('#tipText').locator('..')).toHaveAttribute('aria-describedby', 'menus-tip');
    await page.locator('#tipText').hover();
    await expect(tip).toHaveClass(/fr-tooltip--shown/);
    await expect(tip).toContainText('pré-rendu');

    await expect(page.locator('#menus-targetText')).toHaveAttribute('aria-describedby', 'menus-tip2');
    await page.locator('#menus-targetText').hover();
    await expect(page.locator('#menus-tip2')).toHaveClass(/fr-tooltip--shown/);
    await expect(page.locator('#menus-tip2')).toHaveText('Infobulle désignée par target');
  });
});
