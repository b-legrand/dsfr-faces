import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/saisie-avancee.xhtml : page RichFaces d'origine migrée par le sed (phase 3, troisième lot) :
// rich:editor, rich:inplaceInput, rich:inplaceSelect, rich:pickList, rich:orderingList, rich:graphValidator.
test.describe('saisie avancée RichFaces migrée (phase 3, lot 3)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/saisie-avancee.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:editor : champ multiligne DSFR, valeur HTML éditée comme texte, a4j:ajax sur change', async ({ page }) => {
    const editor = page.getByLabel('Contenu de la page');
    await expect(editor).toHaveAttribute('id', 'advanced-editor');
    await expect(editor).toHaveClass('fr-input dsfr-faces-editor');
    await expect(editor).toHaveAttribute('rows', '10');
    await expect(editor).toHaveValue('<p>Bonjour <strong>DSFR</strong></p>');
    await expect(page.locator('#advanced-preview strong')).toHaveText('DSFR');
    await markWindow(page);
    await editor.fill('<p>Texte <em>modifié</em></p>');
    await editor.blur();
    await expect(page.locator('#advanced-preview em')).toHaveText('modifié');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:inplaceInput / inplaceSelect : champ et liste DSFR toujours modifiables', async ({ page }) => {
    const name = page.locator('#advanced-name-input');
    await expect(page.locator('#advanced-name')).toHaveClass(/fr-input-group/);
    await expect(name).toHaveClass(/fr-input/);
    await expect(name).toHaveAttribute('placeholder', 'cliquez pour saisir votre nom');
    await expect(page.getByLabel('cliquez pour saisir votre nom')).toHaveCount(1); // accessible name
    const color = page.locator('select#advanced-color');
    await expect(color).toHaveClass(/fr-select/);
    await expect(color.locator('option')).toHaveText(['Double-cliquez pour choisir', 'Bleu', 'Blanc', 'Rouge']);
    await expect(color).toHaveValue('bleu');

    await name.fill('Marianne');
    await color.selectOption('rouge');
    await page.locator('#advanced-apply').click();
    await expect(page.locator('#advanced-summary')).toContainText('nom : Marianne ; couleur : rouge');
  });

  test('rich:pickList : déplacement et ordre des éléments, valeur envoyée dans l’ordre', async ({ page }) => {
    const pickList = page.locator('#advanced-cities');
    await expect(pickList).toHaveAttribute('role', 'group');
    const source = pickList.getByLabel('Villes disponibles');
    const target = pickList.getByLabel('Villes choisies');
    await expect(source.locator('option')).toHaveCount(22);
    await expect(target.locator('option')).toHaveText(['Brest']);

    await source.selectOption(['Nantes', 'Lyon']);
    await pickList.getByRole('button', { name: 'Ajouter', exact: true }).click();
    await expect(target.locator('option')).toHaveText(['Brest', 'Nantes', 'Lyon']);
    await expect(source.locator('option')).toHaveCount(20);
    await target.selectOption('Lyon');
    await pickList.getByRole('button', { name: 'Premier' }).click();
    await expect(target.locator('option')).toHaveText(['Lyon', 'Brest', 'Nantes']);
    await expect(pickList.locator('.dsfr-faces-pick-list__values input')).toHaveCount(3);

    await page.locator('#advanced-apply').click();
    await expect(page.locator('#advanced-summary')).toContainText('Choisies : Lyon, Brest, Nantes ;');
  });

  test('rich:pickList avec colonnes : texte des colonnes, a4j:ajax sur chaque changement, double clic', async ({ page }) => {
    const pickList = page.locator('#advanced-team');
    const source = pickList.getByLabel('Communes');
    const target = pickList.getByLabel('Équipe');
    await expect(source.locator('option').first()).toHaveText('Nantes – Loire-Atlantique');
    await expect(target.locator('option')).toHaveCount(0);
    await markWindow(page);
    await pickList.getByRole('button', { name: 'Tout ajouter' }).click();
    await expect(target.locator('option')).toHaveCount(23);
    await expect(page.locator('#advanced-changes')).toHaveText('Modifications : 1');
    await target.selectOption('Albi');
    await target.locator('option[value="Albi"]').dispatchEvent('dblclick');
    await expect(source.locator('option')).toHaveText(['Albi – Tarn']);
    await expect(page.locator('#advanced-changes')).toHaveText('Modifications : 2');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:orderingList : itemLabel avec var, colonnes, nouvel ordre écrit dans le modèle', async ({ page }) => {
    const order = page.locator('#advanced-order');
    const list = order.locator('select');
    await expect(list.locator('option')).toHaveText(['Ville de Nantes', 'Ville de Rennes', 'Ville de Brest', 'Ville de Quimper']);
    await list.selectOption('Brest');
    await order.getByRole('button', { name: 'Monter' }).click();
    await expect(list.locator('option')).toHaveText(['Ville de Nantes', 'Ville de Brest', 'Ville de Rennes', 'Ville de Quimper']);
    await list.selectOption('Nantes');
    await order.getByRole('button', { name: 'Dernier' }).click();
    await expect(list.locator('option')).toHaveText(['Ville de Brest', 'Ville de Rennes', 'Ville de Quimper', 'Ville de Nantes']);

    const ranking = page.locator('#advanced-ranking select');
    await expect(ranking.locator('option').first()).toHaveText('Nantes – 323204');
    await ranking.selectOption('Brest');
    await page.locator('#advanced-ranking').getByRole('button', { name: 'Premier' }).click();

    await page.locator('#advanced-apply').click();
    await expect(page.locator('#advanced-summary')).toContainText(
      'ordre : Brest, Rennes, Quimper, Nantes ; classement : Brest, Nantes, Albi, Lyon');
  });

  test('rich:graphValidator : contrainte sur l’objet entier, après la validation des champs', async ({ page }) => {
    const pass = page.locator('#password-pass');
    const conf = page.locator('#password-conf');
    const mismatch = page.getByText('Les deux mots de passe doivent être identiques.');
    await pass.fill('secret12');
    await conf.fill('secret13');
    await page.locator('#password-store').click();
    await expect(mismatch).toBeVisible();
    await expect(page.getByText('Mot de passe modifié')).toHaveCount(0);

    // field constraint first: the object is not validated
    await pass.fill('court');
    await conf.fill('court');
    await page.locator('#password-store').click();
    await expect(page.getByText('Au moins 8 caractères.')).toBeVisible();
    await expect(mismatch).toHaveCount(0);

    await pass.fill('secret12');
    await conf.fill('secret12');
    await page.locator('#password-store').click();
    await expect(page.getByText('Mot de passe modifié')).toBeVisible();
    await expect(mismatch).toHaveCount(0);
  });
});
