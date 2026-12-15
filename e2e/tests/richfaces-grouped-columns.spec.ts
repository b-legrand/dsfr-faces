import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/colonnes-groupees.xhtml : page RichFaces d'origine migrée par le sed : rich:columnGroup dans le
// corps d'un tableau (chaque enregistrement sur deux lignes), champ et colonne triable dans le groupe.
test.describe('colonnes groupées dans le corps d\'un tableau RichFaces migré', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/colonnes-groupees.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  const names = (page: import('@playwright/test').Page) => page.locator('#grouped-communes tbody td[rowspan="2"]');

  test('deux lignes par enregistrement, en-têtes sur deux lignes, rowspan et colspan', async ({ page }) => {
    const table = page.locator('#grouped-communes table');
    await expect(table.locator('thead tr')).toHaveCount(2);
    await expect(table.locator('thead th').first()).toHaveAttribute('rowspan', '2');
    await expect(table.getByRole('columnheader', { name: 'Département' })).toHaveAttribute('colspan', '2');
    await expect(table.locator('tbody tr')).toHaveCount(8);
    await expect(table.locator('tbody tr').nth(0)).toHaveClass('odd');
    await expect(table.locator('tbody tr').nth(1)).toHaveClass('odd details');
    await expect(table.locator('tbody tr').nth(3)).toHaveClass('even details');
    await expect(names(page)).toHaveText(['Nantes', 'Albi', 'Brest', 'Lyon']);
    await expect(page.locator('#grouped-communes-1-comment')).toBeVisible();
    await expect(page.getByLabel('Commentaire pour Lyon')).toHaveAttribute('id', 'grouped-communes-3-comment');
  });

  test('a4j:ajax dans le groupe : seul ce champ, de cette ligne, est enregistré', async ({ page }) => {
    await markWindow(page);
    await page.getByLabel('Commentaire pour Brest').fill('x'.repeat(25)); // not executed
    await page.getByLabel('Commentaire pour Albi').fill('Belle ville');
    await page.getByLabel('Commentaire pour Albi').blur();
    await expect(page.locator('#commentList li')).toHaveText(['Albi : Belle ville']);
    expect(await isSameWindow(page)).toBe(true);
  });

  test('validation par ligne, saisies conservées, puis enregistrement', async ({ page }) => {
    await page.getByLabel('Commentaire pour Brest').fill('x'.repeat(25));
    await page.getByLabel('Commentaire pour Lyon').fill('Port');
    await page.locator('#grouped-save').click();
    await expect(page.locator('#grouped-communes tbody tr').nth(5)).toContainText('20');
    await expect(page.locator('#grouped-communes tbody tr').nth(7)).not.toContainText('20');
    await expect(page.getByLabel('Commentaire pour Lyon')).toHaveValue('Port');
    await expect(page.locator('#saves')).toHaveText('Enregistrements : 0');
    // leaving the fields sent their a4j:ajax: Lyon saved, Brest invalid
    await expect(page.locator('#commentList li')).toHaveText(['Lyon : Port']);

    await page.getByLabel('Commentaire pour Brest').fill('Ok');
    await page.locator('#grouped-save').click();
    await expect(page.locator('#saves')).toHaveText('Enregistrements : 1');
    await expect(page.locator('#commentList li')).toHaveText(['Brest : Ok', 'Lyon : Port']);
  });

  test('tri sur une colonne du groupe : les champs suivent leurs lignes, sans enregistrer', async ({ page }) => {
    await page.getByLabel('Commentaire pour Lyon').fill('Port');
    await page.locator('#grouped-save').click();
    await expect(page.locator('#commentList li')).toHaveText(['Lyon : Port']);

    // typed without leaving the field (no change event, so no a4j:ajax): sent with the sort request only
    await page.getByLabel('Commentaire pour Nantes').evaluate((input: HTMLInputElement) => { input.value = 'Non enregistré'; });
    const population = page.getByRole('columnheader', { name: 'Population' });
    await population.getByRole('button').click();
    await expect(population).toHaveAttribute('aria-sort', 'ascending');
    await expect(names(page)).toHaveText(['Albi', 'Brest', 'Nantes', 'Lyon']);
    await expect(page.getByLabel('Commentaire pour Lyon')).toHaveValue('Port');
    await expect(page.getByLabel('Commentaire pour Nantes')).toHaveValue('');
    await expect(page.locator('#commentList li')).toHaveText(['Lyon : Port']);
  });
});
