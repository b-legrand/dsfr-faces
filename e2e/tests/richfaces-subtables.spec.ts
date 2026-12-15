import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/sous-tableaux.xhtml : page RichFaces d'origine migrée par le sed : champs dans un
// rich:collapsibleSubTable (identifiants par ligne, validation, a4j:ajax dans une ligne, enregistrement).
test.describe('sous-tableaux modifiables RichFaces migrés', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/sous-tableaux.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('un champ par ligne de tableau et de sous-tableau, avec son libellé', async ({ page }) => {
    await expect(page.getByLabel('Montant de Nantes, Mardi')).toHaveValue('40.00');
    await expect(page.getByLabel('Montant de Lyon, Vendredi')).toHaveValue('18.25');
    await expect(page.locator('#expenses-trips-1-items-2-amount')).toHaveValue('18.25');
    await expect(page.locator('#expenses-trips-0-items-footer')).toContainText('65.50');
    await expect(page.locator('#grandTotal')).toHaveText('125.75');
  });

  test('a4j:ajax dans une ligne du sous-tableau : seul ce champ est exécuté', async ({ page }) => {
    await markWindow(page);
    // invalid value elsewhere: not executed, so no error
    await page.getByLabel('Montant de Nantes, Lundi').fill('abc');
    await page.getByLabel('Montant de Lyon, Jeudi').fill('50');
    await page.getByLabel('Montant de Lyon, Jeudi').blur();
    await expect(page.locator('#grandTotal')).toHaveText('145.75');
    await expect(page.locator('#expenses-trips')).not.toContainText('nombre');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('validation par ligne : erreur sur le bon champ, saisies conservées, puis enregistrement', async ({ page }) => {
    await page.getByLabel('Montant de Nantes, Mardi').fill('abc');
    await page.getByLabel('Commentaire de Lyon, Mercredi').fill('Taxi');
    await page.getByLabel('Montant de Lyon, Vendredi').fill('2000');
    await page.locator('#expenses-save').click();
    const mardi = page.locator('#expenses-trips-0-items-row-1');
    const vendredi = page.locator('#expenses-trips-1-items-row-2');
    await expect(mardi).toContainText('nombre');
    await expect(vendredi).toContainText('1000');
    await expect(page.locator('#expenses-trips-0-items-row-0')).not.toContainText('nombre');
    await expect(page.getByLabel('Montant de Nantes, Mardi')).toHaveValue('abc');
    await expect(page.getByLabel('Commentaire de Lyon, Mercredi')).toHaveValue('Taxi');
    await expect(page.locator('#saves')).toHaveText('Enregistrements : 0');

    await page.getByLabel('Montant de Nantes, Mardi').fill('10');
    await page.getByLabel('Montant de Lyon, Vendredi').fill('8.25');
    await page.locator('#expenses-save').click();
    await expect(page.locator('#saves')).toHaveText('Enregistrements : 1');
    await expect(page.locator('#expenses-trips-0-items-footer')).toContainText('35.50');
    await expect(page.locator('#expenses-trips-1-items-footer')).toContainText('50.25');
    await expect(page.locator('#grandTotal')).toHaveText('85.75');
    await expect(page.getByLabel('Commentaire de Lyon, Mercredi')).toHaveValue('Taxi');
    await expect(mardi).not.toContainText('nombre');
  });

  test('sous-tableau replié : ses champs sont envoyés et enregistrés', async ({ page }) => {
    await page.getByLabel('Montant de Lyon, Jeudi').fill('31');
    const toggler = page.locator('#expenses-trips-1-items-row-0').locator('xpath=preceding-sibling::tr[1]')
      .getByRole('button');
    await toggler.click();
    await expect(page.getByLabel('Montant de Lyon, Jeudi')).toBeHidden();
    await page.locator('#expenses-save').click();
    await expect(page.locator('#saves')).toHaveText('Enregistrements : 1');
    await expect(page.locator('#grandTotal')).toHaveText('126.75');
  });
});
