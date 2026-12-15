import { test, expect } from './fixtures';

// richfaces/tableaux.xhtml : page RichFaces d'origine migrée par le sed (phase 3, quatrième lot) :
// rich:columnGroup, rich:collapsibleSubTable, rich:collapsibleSubTableToggler, rich:chart*.
test.describe('tableaux et graphiques RichFaces migrés (phase 3, lot 4)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/tableaux.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:columnGroup : en-têtes groupés (colspan, rowspan, breakRowBefore)', async ({ page }) => {
    const head = page.locator('#tables-expenses thead');
    await expect(head.locator('tr')).toHaveCount(2);
    await expect(head.locator('tr').first().locator('th')).toHaveText(['Ville et jour', 'Dépenses', 'Sous-totaux']);
    await expect(head.locator('tr').first().locator('th').nth(1)).toHaveAttribute('colspan', '3');
    await expect(head.locator('tr').first().locator('th').nth(1)).toHaveAttribute('scope', 'colgroup');
    await expect(head.locator('tr').first().locator('th').first()).toHaveAttribute('rowspan', '2');
    await expect(head.locator('tr').nth(1).locator('th')).toHaveText(['Repas', 'Hôtels', 'Transports']);
    await expect(page.locator('#tables-expenses caption')).toHaveCount(0);
  });

  test('rich:collapsibleSubTable : lignes, totaux et pied après chaque ligne ; rich:collapsibleSubTableToggler', async ({ page }) => {
    const table = page.locator('#tables-expenses tbody');
    await expect(table.locator('tr').first().locator('td')).toHaveAttribute('colspan', '5');
    await expect(table.locator('tr').first()).toContainText('Nantes');
    const nantesRows = table.locator('[data-dsfr-faces-subtable="tables-expenses-0-items"]');
    await expect(nantesRows).toHaveCount(4);
    await expect(nantesRows.nth(0).locator('td')).toHaveText(['Lundi', /25[.,]00/, /90[.,]00/, /30[.,]00/, /145[.,]00/]);
    await expect(nantesRows.nth(2).locator('td').nth(1)).toHaveText(/55[.,]00/);
    await expect(nantesRows.nth(3)).toHaveText('2 dépense(s) à Nantes');
    await expect(table.locator('[data-dsfr-faces-subtable="tables-expenses-1-items"]').first()).toContainText('Mercredi');

    const toggler = table.locator('tr').first().getByRole('button', { name: 'Détail' });
    await expect(toggler).toHaveAttribute('aria-expanded', 'true');
    await toggler.click();
    await expect(toggler).toHaveAttribute('aria-expanded', 'false');
    await expect(nantesRows.first()).toBeHidden();
    await expect(table.locator('[data-dsfr-faces-subtable="tables-expenses-1-items"]').first()).toBeVisible();
    await toggler.click();
    await expect(nantesRows.first()).toBeVisible();
  });

  test('rich:chart : tableau DSFR des données (séries de a4j:repeat, série en map)', async ({ page }) => {
    const chart = page.locator('#tables-emissions');
    await expect(chart).toHaveClass(/fr-table/);
    await expect(chart.locator('caption')).toHaveText('Émissions de CO2 par habitant (tonnes par habitant)');
    await expect(chart.locator('thead th')).toHaveText(['Année', 'France', 'Allemagne']);
    await expect(chart.locator('tbody th[scope=row]')).toHaveText(['1990', '2000', '2010']);
    await expect(chart.locator('tbody tr').first().locator('td')).toHaveText(['6.9', '12.9']);
    const pie = page.locator('#tables-pie');
    await expect(pie.locator('thead th')).toHaveText(['', 'Valeur']);
    await expect(pie.locator('tbody th')).toHaveText(['Agriculture', 'Industrie', 'Services']);
    await expect(pie.locator('tbody td')).toHaveText(['1.6', '17.9', '80.5']);
  });
});
