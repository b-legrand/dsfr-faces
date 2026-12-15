import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/arbres.xhtml : page RichFaces d'origine migrée par le sed (phase 3, quatrième lot) :
// rich:tree, rich:treeNode, rich:treeModelAdaptor, rich:treeModelRecursiveAdaptor, rich:contextMenu sur un arbre.
test.describe('arbres RichFaces migrés (phase 3, lot 4)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/arbres.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:tree : listes imbriquées, boutons de dépliage accessibles, au clavier', async ({ page }) => {
    const tree = page.locator('#trees-tree');
    const france = tree.getByRole('button', { name: 'Sous-éléments de France' });
    await expect(france).toHaveAttribute('aria-expanded', 'false');
    await expect(tree.getByRole('link', { name: 'Loire-Atlantique' })).toBeHidden();
    await france.focus();
    await page.keyboard.press('Enter');
    await expect(france).toHaveAttribute('aria-expanded', 'true');
    await expect(tree.getByRole('link', { name: 'Loire-Atlantique' })).toBeVisible();
    await expect(page.locator('input[name="trees-tree-expanded"]')).toHaveValue('0');
    await page.keyboard.press('Space');
    await expect(france).toHaveAttribute('aria-expanded', 'false');
    await expect(tree.getByRole('link', { name: 'Loire-Atlantique' })).toBeHidden();
  });

  test('rich:tree selectionType="ajax" : selectionChangeListener, getRowData, dépliage conservé', async ({ page }) => {
    const tree = page.locator('#trees-tree');
    await tree.getByRole('button', { name: 'Sous-éléments de France' }).click();
    await tree.getByRole('button', { name: 'Sous-éléments de Loire-Atlantique' }).click();
    await markWindow(page);
    const nantes = tree.getByRole('link', { name: 'Nantes - 323204 habitants' });
    await nantes.click();
    await expect(page.locator('#selectedName')).toHaveText('Nantes');
    await expect(page.locator('#selectedPopulation')).toHaveText('(323204 habitants)');
    await expect(page.locator('#selections')).toHaveText('– sélections : 1');
    // the tree was re-rendered: selection and expanded nodes kept
    await expect(tree.getByRole('link', { name: 'Nantes - 323204 habitants' })).toHaveAttribute('aria-current', 'true');
    await tree.getByRole('link', { name: 'Loire-Atlantique' }).click();
    await expect(page.locator('#selectedName')).toHaveText('Loire-Atlantique');
    await expect(page.locator('#selectedPopulation')).toHaveCount(0);
    await expect(page.locator('#selections')).toHaveText('– sélections : 2');
    await expect(tree.locator('[aria-current="true"]')).toHaveCount(1);
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:treeNode : types, useDefaultNode et facette defaultNode, arbre sans nodeType', async ({ page }) => {
    await expect(page.locator('#trees-noDefault .dsfr-faces-tree__node')).toHaveCount(1); // other types skipped
    await expect(page.locator('#trees-noDefault .dsfr-faces-tree__node--leaf')).toHaveCount(1);
    const withFacet = page.locator('#trees-withFacet .dsfr-faces-tree__label');
    await expect(withFacet.nth(1)).toHaveText('department / Loire-Atlantique');
    await expect(withFacet.nth(2)).toHaveText('commune / Nantes');
    const plain = page.locator('#trees-plain .dsfr-faces-tree__label');
    await expect(plain.nth(0)).toHaveText('France');
    await expect(plain.nth(2)).toHaveText('Nantes');
  });

  test('rich:treeModelRecursiveAdaptor / treeModelAdaptor : dossiers récursifs puis fichiers', async ({ page }) => {
    const files = page.locator('#trees-files');
    const labels = files.locator(':scope > ul > li > ul > li > .dsfr-faces-tree__row .dsfr-faces-tree__label');
    await expect(files.locator(':scope > ul > li > .dsfr-faces-tree__row .dsfr-faces-tree__label')).toHaveText(['src', 'docs']);
    await files.getByRole('button', { name: 'Sous-éléments de src' }).click();
    await expect(labels.filter({ visible: true })).toHaveText(['main', 'test', 'README.md']);
    await files.getByRole('button', { name: 'Sous-éléments de main' }).click();
    await files.getByRole('button', { name: 'Sous-éléments de java' }).click();
    await expect(files.getByText('Bean.java')).toBeVisible();
    await expect(files.locator('li:has(> .dsfr-faces-tree__row > [id$="-label"]:text-is("Bean.java"))'))
      .toHaveClass(/dsfr-faces-tree__node--leaf/);
  });

  test('rich:contextMenu sur un arbre : sélection puis menu, modale avec le détail', async ({ page }) => {
    const tree = page.locator('#trees-tree');
    await tree.getByRole('link', { name: 'France' }).click();
    await expect(page.locator('#selectedName')).toHaveText('France');
    await tree.getByRole('link', { name: 'France' }).click({ button: 'right' });
    await page.locator('#trees-view').click();
    await expect(page.locator('dialog#popup')).toBeVisible();
    await expect(page.locator('#popupName')).toHaveText('Nom : France');
  });
});
