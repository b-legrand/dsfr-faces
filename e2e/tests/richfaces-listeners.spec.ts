import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/ecouteurs.xhtml : page RichFaces d'origine migrée par le sed : rich:itemChangeListener,
// rich:panelToggleListener, rich:treeToggleListener, rich:treeSelectionChangeListener, attributs
// itemChangeListener et toggleListener. Les écouteurs écrivent dans un journal (a4j:outputPanel ajaxRendered).
test.describe('écouteurs RichFaces migrés', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/ecouteurs.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  const log = (page: import('@playwright/test').Page) => page.locator('#logList li');

  test('rich:tabPanel itemChangeListener : changement d\'onglet en ajax', async ({ page }) => {
    await markWindow(page);
    await page.getByRole('tab', { name: 'Second' }).click();
    await expect(page.locator('#secondText')).toBeVisible();
    await expect(log(page)).toHaveText(['Onglet : first → second']);
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:itemChangeListener : panneau à bascule (listener) et accordéon (type)', async ({ page }) => {
    await page.locator('#listeners-next1').click();
    await expect(page.locator('#step2Text')).toBeVisible();
    await expect(log(page)).toHaveText(['Étape : step1 → step2']);
    await page.getByRole('button', { name: 'Seconde question' }).click();
    await expect(page.locator('#a2')).toBeVisible();
    await expect(log(page)).toHaveText(['Étape : step1 → step2', 'Question : null → q2']);
  });

  test('rich:collapsiblePanel : toggleListener et rich:panelToggleListener, sans valider le contenu', async ({ page }) => {
    const header = page.getByRole('button', { name: 'Détails', exact: true });
    await header.click();
    await expect(log(page)).toHaveText(['Panneau ouvert', 'Panneau (type) : ouvert']);
    // the notification only decodes the panel: its required field is not validated
    await expect(page.locator('#listeners-msgs')).not.toContainText('valeur');
    await header.click();
    await expect(log(page)).toHaveText(['Panneau ouvert', 'Panneau (type) : ouvert', 'Panneau fermé',
      'Panneau (type) : fermé']);
    await header.click();
    await page.locator('#listeners-name').fill('Camille');
    await page.locator('#listeners-save').click();
    await expect(log(page).last()).toHaveText('Enregistré : Camille');
  });

  test('rich:tree : treeToggleListener (arbre et nœud), treeSelectionChangeListener', async ({ page }) => {
    const tree = page.locator('#listeners-tree');
    const france = tree.getByRole('button', { name: 'Sous-éléments de France' });
    await france.click();
    await expect(log(page)).toHaveText(['Nœud France ouvert', 'Pays basculé']);
    await tree.getByRole('button', { name: 'Sous-éléments de Loire-Atlantique' }).click();
    await expect(log(page).last()).toHaveText('Nœud Loire-Atlantique ouvert');
    await tree.getByRole('link', { name: 'Nantes', exact: true }).click();
    await expect(log(page).last()).toHaveText('Sélection : [0.0.0]');
    // the selection re-rendered the tree: no spurious toggle event afterwards
    await expect(tree.getByRole('button', { name: 'Sous-éléments de France' })).toHaveAttribute('aria-expanded', 'true');
    await tree.getByRole('button', { name: 'Sous-éléments de France' }).click();
    await expect(log(page)).toHaveText(['Nœud France ouvert', 'Pays basculé', 'Nœud Loire-Atlantique ouvert',
      'Sélection : [0.0.0]', 'Nœud France fermé', 'Pays basculé']);
  });
});
