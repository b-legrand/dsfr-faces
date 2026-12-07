import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/affichage.xhtml : page RichFaces d'origine migrée par le sed (phase 3, deuxième lot) :
// rich:list, rich:dataGrid, rich:inputNumberSlider, rich:inputNumberSpinner, rich:validator,
// rich:progressBar (ajax et client), rich:notify, rich:notifyMessages, rich:notifyStack.
test.describe('affichage et saisie RichFaces migrés (phase 3, lot 2)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/affichage.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:list : liste ordonnée et liste de définitions paginée (rows)', async ({ page }) => {
    await expect(page.locator('ol#data-departments > li')).toHaveText(['Finistère', 'Loire-Atlantique', 'Rhône', 'Tarn']);
    const definitions = page.locator('dl#data-definitions');
    await expect(definitions.locator('dt')).toHaveText(['Nantes', 'Albi', 'Brest']);
    await expect(definitions.locator('dd')).toHaveText(['Loire-Atlantique', 'Tarn', 'Finistère']);
  });

  test('rich:dataGrid : grille DSFR, un id par ligne, rowKeyVar, pagination par le dataScroller du pied', async ({ page }) => {
    const grid = page.locator('#data-grid');
    const cards = grid.locator('.dsfr-faces-data-grid__cell .fr-card');
    await expect(cards).toHaveCount(6);
    await expect(grid.locator('.fr-grid-row')).toHaveAttribute('style', /--dsfr-faces-columns:\s*3/);
    await expect(cards.first().locator('.fr-card__title')).toHaveText('Nantes');
    await expect(cards.first().locator('.fr-card__desc')).toHaveText('1. Loire-Atlantique');
    const ids = await cards.evaluateAll((els) => els.map((e) => e.id));
    expect(new Set(ids).size).toBe(6);

    await markWindow(page);
    await page.locator('#data-grid-gridScroller').getByRole('link', { name: '2', exact: true }).click();
    await expect(cards.first().locator('.fr-card__title')).toHaveText('Angers');
    await expect(cards.first().locator('.fr-card__desc')).toHaveText('7. Maine-et-Loire');
    await expect(page.locator('#data-grid-gridScroller [aria-current=page]')).toHaveText('2');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:inputNumberSlider / inputNumberSpinner : curseur DSFR et champ nombre, valeurs envoyées', async ({ page }) => {
    const slider = page.locator('#inputs-volume-input');
    await expect(page.locator('#inputs-volume')).toHaveClass(/fr-range-group/);
    await expect(slider).toHaveAttribute('type', 'range');
    await expect(slider).toHaveAttribute('step', '10');
    await expect(slider).toHaveValue('30');
    await expect(page.locator('label[for=inputs-volume-input]')).toHaveText('Volume');
    const spinner = page.locator('#inputs-quantity-input');
    await expect(spinner).toHaveAttribute('type', 'number');
    await expect(spinner).toHaveAttribute('min', '1');
    await expect(spinner).toHaveAttribute('max', '10');
    await expect(spinner).toHaveValue('2');

    await slider.fill('60');
    await spinner.fill('3');
    await page.locator('#inputs-code').fill('29000');
    await page.locator('#inputs-town').fill('Brest');
    await page.locator('#inputs-apply').click();
    await expect(page.locator('#inputs-summary')).toHaveText('Volume 60, quantité 3, code 29000');
    // rich:notifyMessages globalOnly: the INFO message in the default stack (top right)
    const notification = page.locator('#dsfr-faces-notify-stack .fr-alert');
    await expect(notification).toHaveCount(1);
    await expect(notification).toHaveClass(/fr-alert--info/);
    // UIMessages defaults: summary only (showDetail="false")
    await expect(notification).toContainText('Préférences appliquées');
  });

  test('rich:validator : validation ajax au changement (imbriqué) et à la sortie du champ (englobant)', async ({ page }) => {
    await markWindow(page);
    await page.locator('#inputs-code').fill('12');
    await page.locator('#inputs-code').blur();
    await expect(page.locator('#inputs-codeMessage .fr-message--error')).toContainText('Code postal');
    await page.locator('#inputs-town').fill('B');
    await page.locator('#inputs-town').blur();
    await expect(page.locator('#inputs-townMessage .fr-message--error')).toContainText('Commune');
    await page.locator('#inputs-code').fill('29000');
    await page.locator('#inputs-code').blur();
    await expect(page.locator('#inputs-codeMessage .fr-message')).toHaveCount(0);
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:progressBar ajax : interrogation périodique, a4j:ajax event="begin", facettes initial et finish', async ({ page }) => {
    const bar = page.locator('#progress-pb');
    await expect(bar.locator('.dsfr-faces-progress-bar__initial')).toBeVisible();
    await expect(bar.locator('progress')).toBeHidden();
    await markWindow(page);
    await page.locator('#progress-start').click();
    await expect(page.locator('#progress-done')).toHaveText('Traitement terminé (4 étapes)', { timeout: 10000 });
    await expect(bar.locator('.dsfr-faces-progress-bar__initial')).toBeHidden();
    await expect(bar).toHaveAttribute('data-enabled', 'false');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:progressBar client : RichFaces.component(id).setValue / getValue, libellé {value}', async ({ page }) => {
    const bar = page.locator('#progress-clientBar');
    await expect(bar.locator('.dsfr-faces-progress-bar__initial')).toHaveText('En attente');
    await page.locator('#progress-advance').click();
    await expect(bar.locator('progress')).toBeVisible();
    await expect(bar.locator('progress')).toHaveJSProperty('value', 40);
    await expect(bar.locator('.dsfr-faces-progress-bar__label')).toHaveText('40 %');
    await page.locator('#progress-advance').click();
    await page.locator('#progress-advance').click();
    await expect(bar.locator('.dsfr-faces-progress-bar__finish')).toHaveText('Terminé');
    await expect(bar.locator('progress')).toBeHidden();
  });

  test('rich:notify + rich:notifyStack : une notification par rendu, pile en bas à droite, escape="false", sticky', async ({ page }) => {
    const stack = page.locator('#notify-stack');
    await expect(stack).toHaveClass(/dsfr-faces-notify-stack--bottom-right/);
    await expect(stack.locator('.fr-alert')).toHaveCount(0);
    await page.locator('#notify-notifyButton').click();
    await expect(stack.locator('.fr-alert')).toHaveCount(1);
    await page.locator('#notify-notifyButton').click();
    const alerts = stack.locator('.fr-alert');
    await expect(alerts).toHaveCount(2);
    // method="last": the newest at the end; escape="false": HTML summary
    await expect(alerts.locator('.fr-alert__title strong')).toHaveText(['Notification n° 1', 'Notification n° 2']);
    await expect(alerts.first().locator('p').nth(1)).toHaveText('Envoyée par le serveur');
    await page.waitForTimeout(1000);
    await expect(alerts).toHaveCount(2); // sticky
    await alerts.first().getByRole('button', { name: 'Masquer le message' }).click();
    await expect(alerts).toHaveCount(1);
    await expect(alerts.locator('strong')).toHaveText('Notification n° 2');
  });
});
