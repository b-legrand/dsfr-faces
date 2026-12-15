import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/medias.xhtml : page RichFaces d'origine migrée par le sed (phase 3, troisième lot) :
// rich:fileUpload, a4j:mediaOutput, a4j:push, rich:contextMenu, rich:hashParam.
const PNG = Buffer.from(
  'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==', 'base64');

test.describe('fichiers, médias et menus contextuels RichFaces migrés (phase 3, lot 3)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/medias.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:fileUpload : ajout de fichier DSFR, envoi ajax, uploadcomplete, a4j:mediaOutput par ligne', async ({ page }) => {
    const group = page.locator('#files-upload');
    await expect(group).toHaveClass(/fr-upload-group/);
    const input = page.getByLabel('Ajouter des fichiers');
    await expect(input).toHaveAttribute('type', 'file');
    await expect(input).toHaveAttribute('accept', '.jpg,.gif,.png,.bmp');
    await expect(input).toHaveAttribute('multiple', 'multiple');
    await expect(group.locator('.fr-hint-text')).toHaveText('Formats acceptés : jpg, gif, png, bmp. Jusqu\'à 3 fichiers.');
    await expect(page.locator('#files-noFiles')).toHaveText('Aucun fichier reçu');

    await markWindow(page);
    await input.setInputFiles({ name: 'carre.png', mimeType: 'image/png', buffer: PNG });
    await expect(page.locator('#files-info [id$="fileName"]')).toHaveText(['carre.png']);
    await expect(page.locator('#files-info [id$="fileSize"]')).toHaveText([String(PNG.length)]);
    await expect(page.locator('#files-noFiles')).toHaveCount(0);
    const thumb = page.locator('#files-info img');
    await expect(thumb).toHaveAttribute('src', /dsfr-faces-media.*time=/);
    await expect.poll(() => thumb.evaluate((img: HTMLImageElement) => img.complete && img.naturalWidth)).toBe(1);
    await expect(page.getByLabel('Ajouter des fichiers')).toHaveValue(''); // ready for the next files
    expect(await isSameWindow(page)).toBe(true);

    await page.locator('#files-clear').click();
    await expect(page.locator('#files-noFiles')).toHaveText('Aucun fichier reçu');
  });

  test('rich:fileUpload : format refusé (ontyperejected) et nombre de fichiers vérifiés dans le navigateur', async ({ page }) => {
    let uploads = 0; // multipart requests only: a4j:push messages of other tests send ajax requests too
    page.on('request', (request) => {
      if ((request.headers()['content-type'] || '').startsWith('multipart/')) {
        uploads++;
      }
    });
    const input = page.getByLabel('Ajouter des fichiers');
    await input.setInputFiles({ name: 'notes.txt', mimeType: 'text/plain', buffer: Buffer.from('texte') });
    await expect(page.locator('#rejected')).toBeVisible();
    await expect(page.locator('#files-upload-messages')).toHaveText('Format de fichier non accepté : notes.txt');
    const four = ['a', 'b', 'c', 'd'].map((n) => ({ name: n + '.png', mimeType: 'image/png', buffer: PNG }));
    await input.setInputFiles(four);
    await expect(page.locator('#files-upload-messages')).toHaveText('Au plus 3 fichiers peuvent être ajoutés.');
    expect(uploads).toBe(0);
  });

  test('a4j:mediaOutput : image et lien générés par createContent, avec la valeur au rendu', async ({ page }) => {
    const square = page.locator('#media-square');
    await expect(square).toHaveAttribute('alt', 'Carré de la couleur choisie');
    const content = (selector: string, attribute: string) => page.evaluate(async ([s, a]) => {
      const response = await fetch(document.querySelector(s)!.getAttribute(a)!);
      return response.headers.get('content-type') + ' ' + await response.text();
    }, [selector, attribute]);
    expect(await content('#media-square', 'src')).toMatch(/^image\/svg\+xml.*fill="#000091"/);
    await expect(page.locator('a#media-download')).toHaveText('Télécharger le carré');
    expect(await content('#media-download', 'href')).toContain('fill="#000091"');

    const before = await square.getAttribute('src');
    await page.locator('#media-color').selectOption('#e1000f');
    await page.locator('#media-process').click();
    await expect(square).not.toHaveAttribute('src', before!);
    expect(await content('#media-square', 'src')).toContain('fill="#e1000f"');
  });

  test('a4j:push : websocket standard, ondataavailable (event.rf.data) puis a4j:ajax dataavailable', async ({ page }) => {
    await expect(page.locator('#pushState')).toHaveText('connecté', { timeout: 15000 });
    await page.locator('#push-publish').click();
    await expect(page.locator('#messages li').first()).toHaveText(/^Message n° \d+$/);
    await expect(page.locator('#push-last')).toHaveText(/Dernier message : Message n° \d+/);
  });

  test('rich:contextMenu : clic droit, position, premier élément focalisé, élément ajax, Échap', async ({ page }) => {
    const menu = page.locator('#ctx-menu');
    await expect(menu).toBeHidden();
    const zone = page.locator('#ctx-zone');
    const box = (await zone.boundingBox())!;
    await zone.click({ button: 'right', position: { x: 40, y: 30 } });
    await expect(menu).toBeVisible();
    await expect(page.locator('#ctx-copy')).toBeFocused();
    const menuBox = (await menu.boundingBox())!;
    expect(Math.abs(menuBox.x - (box.x + 40))).toBeLessThan(5);
    await expect(menu.locator('.dsfr-faces-dropdown__separator')).toHaveCount(1);

    await markWindow(page);
    await page.locator('#ctx-paste').click();
    await expect(page.locator('#ctx-action')).toHaveText('Action : Coller');
    await expect(menu).toBeHidden();
    expect(await isSameWindow(page)).toBe(true);

    await zone.click({ button: 'right' });
    await expect(menu).toBeVisible();
    await page.keyboard.press('Escape');
    await expect(menu).toBeHidden();

    await zone.click({ button: 'right' });
    await page.locator('#ctx-bold').click();
    await expect(page.locator('#zoneText')).toHaveClass(/fr-text--bold/);
    await expect(menu).toBeHidden();
  });

  test('rich:contextMenu showEvent="click" : ouverture au clic, fermeture par un clic à l’extérieur', async ({ page }) => {
    const menu = page.locator('#ctx-clickMenu');
    await page.locator('#ctx-clickTarget').click();
    await expect(menu).toBeVisible();
    await page.locator('#content > h1').click();
    await expect(menu).toBeHidden();
    await page.locator('#ctx-clickTarget').click();
    await page.locator('#ctx-about').click();
    await expect(page.locator('#aboutText')).toBeVisible();
    await expect(menu).toBeHidden();
  });

  test('rich:hashParam : objet passé à l’opération de rich:componentControl', async ({ page }) => {
    const button = page.locator('#ctx-showPopup');
    await expect(button).toHaveAttribute('onclick',
      /params:\[\(event\),\{'width':'500','height':'300','left':\(\(window\.innerWidth\/2\)-250\)\}\]/);
    await button.click();
    await expect(page.locator('dialog#pp')).toBeVisible();
    await page.locator('#pp').getByRole('link', { name: 'Fermer' }).click();
    await expect(page.locator('dialog#pp')).toBeHidden();
  });
});
