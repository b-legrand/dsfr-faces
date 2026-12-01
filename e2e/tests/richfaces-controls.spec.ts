import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/controles.xhtml : page RichFaces d'origine migrée par le sed (phase 3, premier lot) :
// rich:focus, rich:placeholder, rich:componentControl, rich:togglePanel / togglePanelItem / toggleControl,
// rich:autocomplete, rich:extendedDataTable, a4j:queue / attachQueue / log (ignorées).
test.describe('contrôles RichFaces migrés (phase 3)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/controles.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:focus : premier champ au chargement, premier champ invalide après une requête ajax', async ({ page }) => {
    await expect(page.locator('#identity-nickname')).toBeFocused();
    await markWindow(page);
    await page.locator('#identity-save').click();
    // the field itself is not re-rendered (render="saved"): rich:focus knows it is invalid
    await expect(page.locator('#identity-nameMessage .fr-message--error')).toHaveCount(1);
    await expect(page.locator('#identity-name')).toBeFocused();
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:placeholder et balises a4j ignorées (queue, attachQueue, log)', async ({ page }) => {
    await expect(page.locator('#identity-nickname')).toHaveAttribute('placeholder', 'Facultatif');
    await expect(page.locator('#identity-name')).toHaveAttribute('placeholder', 'Votre nom');
    // the request still works with a4j:attachQueue inside the button
    await page.locator('#identity-name').fill('Dupont');
    await page.locator('#identity-save').click();
    await expect(page.locator('#identity-saved')).toHaveText('Enregistré : Dupont');
  });

  test('rich:componentControl : ouvre et ferme la modale sans envoyer le formulaire', async ({ page }) => {
    await markWindow(page);
    await page.locator('#controls-openPopup').click();
    await expect(page.locator('#controls-popup')).toHaveClass(/fr-modal--opened/);
    await page.locator('#controls-closePopup').click();
    await expect(page.locator('#controls-popup')).not.toHaveClass(/fr-modal--opened/);
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:togglePanel + rich:toggleControl : @next, @prev, élément nommé, état gardé côté serveur', async ({ page }) => {
    await markWindow(page);
    const step = (n: number) => page.locator(`#step${n}Text`);
    await expect(step(1)).toBeVisible();
    await expect(step(2)).toBeHidden();

    await page.locator('#controls-next1').click();
    await expect(step(2)).toBeVisible();
    await expect(step(1)).toBeHidden();
    await expect(page.locator('#controls-wizard-active')).toHaveValue('step2');

    await page.locator('#controls-prev2').click();
    await expect(step(1)).toBeVisible();

    // toggleControl on an a4j:outputPanel (click), with targetPanel and a named item
    await page.locator('#controls-goLast').click();
    await expect(step(3)).toBeVisible();
    expect(await isSameWindow(page)).toBe(true);

    // the active item is sent with the next request and written back to the bean
    await page.locator('#controls-showStep').click();
    await expect(page.locator('#controls-stepText')).toHaveText('step3');
    await expect(step(3)).toBeVisible();
  });

  test('rich:toggleControl sur des onglets : @next', async ({ page }) => {
    const tabs = page.locator('#controls-tabs [role=tab]');
    await expect(tabs.nth(0)).toHaveAttribute('aria-selected', 'true');
    await page.locator('#controls-nextTab').click();
    await expect(tabs.nth(1)).toHaveAttribute('aria-selected', 'true');
  });

  test('rich:autocomplete cachedAjax : suggestions du préfixe, une requête par préfixe', async ({ page }) => {
    const requests: string[] = [];
    page.on('request', (request) => {
      const body = request.postData() ?? '';
      if (body.includes('fr.gouv.dsfr.autocomplete')) {
        requests.push(body);
      }
    });
    const input = page.locator('#controls-city-input');
    await input.pressSequentially('B');
    await page.waitForTimeout(400);
    expect(requests).toHaveLength(0); // minChars="2"

    await input.pressSequentially('r');
    const options = page.locator('#controls-city-list option');
    await expect(options).toHaveCount(1);
    await expect(options.first()).toHaveAttribute('value', 'Brest');

    await input.pressSequentially('es');
    await page.waitForTimeout(400);
    expect(requests).toHaveLength(1); // same 2-character prefix: the browser filters the list

    await input.fill('Ch');
    await expect(options.first()).toHaveAttribute('value', 'Cholet');
    expect(requests).toHaveLength(2);

    // suggestion requests did not update the model
    await page.locator('#controls-choose').click();
    await expect(page.locator('#controls-chosen')).toHaveText('Ch /');
  });

  test('rich:autocomplete client : toutes les suggestions avec la page', async ({ page }) => {
    const options = page.locator('#controls-commune-list option');
    await expect(options).toHaveCount(23); // every commune of the bean
    await expect(options.nth(1)).toHaveAttribute('value', 'Albi');
    await page.locator('#controls-commune-input').fill('Albi');
    await page.locator('#controls-choose').click();
    await expect(page.locator('#controls-chosen')).toHaveText('/ Albi');
  });

  test('rich:extendedDataTable : tableau DSFR paginé', async ({ page }) => {
    const table = page.locator('#controls-edt');
    await expect(table).toHaveClass(/fr-table/);
    await expect(table.locator('tbody tr')).toHaveCount(4);
    await expect(table.locator('tbody tr').first()).toContainText('Nantes');
    await page.locator('#controls-edtScroller').getByRole('link', { name: '2', exact: true }).click();
    await expect(table.locator('tbody tr').first()).toContainText('Quimper');
  });
});
