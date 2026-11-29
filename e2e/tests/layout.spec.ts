import { test, expect } from './fixtures';

// layout.xhtml : mise en page DSFR (dsfr:skiplinks, dsfr:header, dsfr:navigation, dsfr:breadcrumb,
// dsfr:link, dsfr:footer). layout-migre.xhtml : les mêmes balises avec xmlns:dsfr = URI RichFaces (gabarit
// d'une application migrée par le sed).

/** Waits for the DSFR JS (modals, collapses, header menu links). */
async function dsfrReady(page: import('@playwright/test').Page) {
  await expect(page.locator('html')).toHaveAttribute('data-fr-js', 'true');
}

test.describe('mise en page DSFR', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('layout.xhtml');
    await dsfrReady(page);
  });

  test("liens d'évitement : premiers éléments focalisables, cibles présentes dans la page", async ({ page }) => {
    const links = page.locator('#skiplinks .fr-skiplinks__list a.fr-link');
    await expect(links).toHaveText(['Contenu', 'Menu', 'Recherche', 'Pied de page']);
    const targets = await links.evaluateAll((as) => as.map((a) => a.getAttribute('href')));
    expect(targets).toEqual(['#content', '#navigation', '#header-search', '#footer']);
    for (const target of targets) {
      await expect(page.locator(target!)).toHaveCount(1);
    }
    await page.keyboard.press('Tab');
    await expect(links.first()).toBeFocused();
  });

  test('en-tête : bloc Marque, service, liens d’outils, page courante', async ({ page }) => {
    const header = page.locator('header#header.fr-header[role=banner]');
    await expect(header.locator('.fr-header__logo .fr-logo')).toHaveText(/République\s*Française/);
    const home = header.locator('.fr-header__service a');
    await expect(home).toHaveAttribute('title', 'Accueil - dsfr-faces - République Française');
    await expect(home).toHaveAttribute('href', /\/dsfr-faces-showcase\/$/);
    await expect(header.locator('.fr-header__service-tagline')).toHaveText('Composants Jakarta Faces pour le DSFR');

    const docs = header.locator('.fr-header__tools-links a#docs');
    await expect(docs).toHaveClass('fr-btn fr-icon-book-2-line');
    await expect(docs).toHaveAttribute('target', '_blank');
    await expect(docs).toHaveAttribute('rel', 'noopener');
    await expect(docs).toHaveAttribute('title', 'Documentation - nouvelle fenêtre');
    await expect(header.locator('a#components')).toHaveAttribute('href', /composants\.xhtml/);

    // outcome of the current view -> aria-current; other links and the submenu button: none
    await expect(page.locator('#navLayout')).toHaveAttribute('aria-current', 'page');
    await expect(page.locator('#navHome')).not.toHaveAttribute('aria-current');
    await expect(page.locator('#navPages')).not.toHaveAttribute('aria-current');
    // alone, a link to the page itself is not marked current
    await expect(page.locator('#withParam')).not.toHaveAttribute('aria-current');
  });

  test('navigation : le sous-menu s’ouvre au clic', async ({ page }) => {
    const button = page.locator('#navPages');
    await expect(button).toHaveAttribute('aria-controls', 'navPages-menu');
    await expect(page.locator('#navInscription')).toBeHidden();
    await button.click();
    await expect(button).toHaveAttribute('aria-expanded', 'true');
    await expect(page.locator('#navPages-menu a.fr-nav__link')).toHaveText(['Inscription', 'Catalogue', 'Balises a4j']);
    await page.locator('#navCatalogue').click();
    await expect(page).toHaveURL(/richfaces\/catalogue\.xhtml/);
  });

  test("fil d'Ariane : dernier élément = page courante, sans lien", async ({ page }) => {
    await expect(page.locator('#breadcrumb-list')).toBeVisible();
    await expect(page.locator('#breadcrumb .fr-breadcrumb__button')).toBeHidden();
    const crumbs = page.locator('#breadcrumb .fr-breadcrumb__link');
    await expect(crumbs).toHaveText(['Accueil', 'Mise en page']);
    await expect(crumbs.first()).toHaveAttribute('href', /index\.xhtml/);
    await expect(crumbs.last()).toHaveAttribute('aria-current', 'page');
    await expect(crumbs.last()).not.toHaveAttribute('href');
  });

  test('lien : outcome, f:param et fragment', async ({ page }) => {
    await page.locator('#withParam').click();
    await expect(page).toHaveURL(/layout\.xhtml.*\?from=lien#links$/);
    await expect(page.locator('#from')).toHaveText('lien');
    await expect(page.locator('#withIcon')).toHaveClass('fr-link fr-icon-arrow-right-line fr-link--icon-right');
    await expect(page.locator('#external')).toHaveAttribute('title', "Système de Design de l'État - nouvelle fenêtre");
  });

  test('recherche (facette search) : formulaire envoyé', async ({ page }) => {
    await page.locator('#search-q').fill('Albi');
    await page.locator('#search-go').click();
    await expect(page.locator('#searchResult')).toHaveText('Résultats pour « Albi »');
  });

  test('pied de page : sites de l’État, liens du bas, licence', async ({ page }) => {
    const footer = page.locator('footer#footer.fr-footer[role=contentinfo]');
    await expect(footer.locator('.fr-footer__content-desc')).toContainText('Showcase de dsfr-faces');
    await expect(footer.locator('.fr-footer__content-link')).toHaveText(
      ['info.gouv.fr', 'service-public.gouv.fr', 'legifrance.gouv.fr', 'data.gouv.fr']);
    await expect(footer.locator('.fr-footer__content-link').first()).toHaveAttribute('target', '_blank');
    await expect(footer.locator('.fr-footer__bottom-link')).toHaveText(['Accessibilité : non conforme', 'Mentions légales']);
    await expect(footer.locator('.fr-footer__bottom-copy a')).toHaveText('licence etalab-2.0');
    await expect(footer.locator('.fr-footer__brand a')).toHaveAttribute('title',
      'Retour à l’accueil du site - République Française');
  });
});

test.describe('mise en page DSFR sur petit écran', () => {
  test.use({ viewport: { width: 390, height: 800 } });

  test.beforeEach(async ({ page }) => {
    await page.goto('layout.xhtml');
    await dsfrReady(page);
  });

  test('menu : modale avec les liens d’outils et la navigation', async ({ page }) => {
    await expect(page.locator('#navigation')).toBeHidden();
    await page.locator('#header-menu-button').click();
    const menu = page.locator('#header-menu');
    await expect(menu).toHaveClass(/fr-modal--opened/);
    // tool links copied by the DSFR JS
    await expect(menu.locator('.fr-header__menu-links a')).toHaveText(['Documentation', 'Composants']);
    await expect(menu.locator('#navHome')).toBeVisible();
    await menu.locator('.fr-btn--close').click();
    await expect(menu).not.toHaveClass(/fr-modal--opened/);
  });

  test("fil d'Ariane replié derrière un bouton", async ({ page }) => {
    const button = page.locator('#breadcrumb .fr-breadcrumb__button');
    await expect(page.locator('#breadcrumb-list')).toBeHidden();
    await button.click();
    await expect(button).toHaveAttribute('aria-expanded', 'true');
    await expect(page.locator('#breadcrumb-list')).toBeVisible();
  });

  test('recherche dans une modale', async ({ page }) => {
    await expect(page.locator('#search-q')).toBeHidden();
    await page.locator('#header-search-button').click();
    await expect(page.locator('#header-search')).toHaveClass(/fr-modal--opened/);
    await page.locator('#search-q').fill('Brest');
    await page.locator('#search-q').press('Enter');
    await expect(page.locator('#searchResult')).toHaveText('Résultats pour « Brest »');
  });
});

test('gabarit migré (xmlns:dsfr = URI RichFaces) : mêmes balises de mise en page', async ({ page }) => {
  await page.goto('layout-migre.xhtml');
  await dsfrReady(page);
  // logo on two lines, no service link -> the home link is on the service name
  await expect(page.locator('#header .fr-logo')).toHaveText(/Ministère\s*de l'exemple/);
  await expect(page.locator('#header .fr-header__service a')).toHaveAttribute('title',
    "Accueil - Application migrée - Ministère de l'exemple");
  await expect(page.locator('#navMigrated')).toHaveAttribute('aria-current', 'page');
  // no search: no search skip link
  await expect(page.locator('#skiplinks a')).toHaveText(['Contenu', 'Menu', 'Pied de page']);
  // govLinks="false" license="false": no content list, no bottom
  await expect(page.locator('#footer .fr-footer__content-list')).toHaveCount(0);
  await expect(page.locator('#footer .fr-footer__bottom')).toHaveCount(0);
  await expect(page.locator('#panel.fr-card')).toBeVisible();
});
