import { test, expect, markWindow, isSameWindow } from './fixtures';

// richfaces/interactions.xhtml : page RichFaces d'origine migrée par le sed (phase 3, quatrième lot) :
// rich:dragSource, rich:dropTarget, rich:dragIndicator, rich:hotKey, rich:jQuery.
test.describe('glisser-déposer et raccourcis RichFaces migrés (phase 3, lot 4)', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('richfaces/interactions.xhtml');
    await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
  });

  test('rich:dragSource / dropTarget : glisser à la souris, dropListener, type refusé', async ({ page }) => {
    const symfony = page.locator('#dnd-src .dsfr-faces-draggable', { hasText: 'Symfony' });
    await expect(symfony).toHaveAttribute('draggable', 'true');
    await markWindow(page);
    await symfony.dragTo(page.locator('#dnd-phptable'));
    await expect(page.locator('#dnd-phptable')).toContainText('Symfony');
    await expect(page.locator('#dnd-src')).not.toContainText('Symfony');
    // a Java framework is not accepted by the PHP zone
    await page.locator('#dnd-src .dsfr-faces-draggable', { hasText: 'Spring' }).dragTo(page.locator('#dnd-phptable'));
    await expect(page.locator('#dnd-src')).toContainText('Spring');
    await expect(page.locator('#dnd-phptable')).not.toContainText('Spring');
    expect(await isSameWindow(page)).toBe(true);
  });

  test('rich:dragSource au clavier : Entrée liste les zones qui acceptent l’élément', async ({ page }) => {
    const laravel = page.locator('#dnd-src .dsfr-faces-draggable', { hasText: 'Laravel' });
    await expect(laravel).toHaveAttribute('tabindex', '0');
    await laravel.focus();
    await page.keyboard.press('Enter');
    const chooser = page.locator('#dsfr-faces-drop-chooser');
    await expect(chooser.getByRole('button')).toHaveText(['Déposer dans : Frameworks PHP']);
    await expect(chooser.getByRole('button').first()).toBeFocused();
    await page.keyboard.press('Enter');
    await expect(page.locator('#dnd-phptable')).toContainText('Laravel');
    await expect(page.locator('#dnd-src')).not.toContainText('Laravel');
  });

  test('rich:hotKey : rich:componentControl sur une liste de choix (selector), a4j:ajax (ctrl+alt+s)', async ({ page }) => {
    const source = page.locator('#keys-pickList-source');
    const target = page.locator('#keys-pickList-target');
    await source.selectOption('Lyon');
    await source.focus();
    await page.keyboard.press('ArrowRight');
    await expect(target.locator('option')).toHaveText(['Brest', 'Lyon']);
    await target.selectOption('Brest');
    await target.focus();
    await page.keyboard.press('ArrowLeft');
    await expect(target.locator('option')).toHaveText(['Lyon']);

    await page.locator('h1').click();
    await page.keyboard.press('Control+Alt+s');
    await expect(page.locator('#keys-saves')).toHaveText('Enregistrements : 1');
  });

  test('rich:jQuery : ignoré avec un avertissement sans jQuery', async ({ page }) => {
    await expect(page.locator('#gallery li').first()).not.toHaveClass(/fr-text--bold/);
  });

  test('rich:jQuery : appels jQuery quand l’application charge jQuery', async ({ page }) => {
    await page.addInitScript(() => {
      // minimal jQuery provided by the application (dsfr-faces does not ship jQuery)
      (window as any).jQuery = (selector: string | Element) => {
        const elements = typeof selector === 'string' ? Array.from(document.querySelectorAll(selector)) : [selector];
        const api = {
          addClass(c: string) { elements.forEach((e) => e.classList.add(c)); return api; },
          on(event: string, fn: EventListener) { elements.forEach((e) => e.addEventListener(event, fn)); return api; },
        };
        return api;
      };
    });
    await page.goto('richfaces/interactions.xhtml');
    const first = page.locator('#gallery li').first();
    await expect(first).toHaveClass(/fr-text--bold/);
    await first.hover();
    await expect(first).toHaveClass(/fr-text--lead/);
  });
});
