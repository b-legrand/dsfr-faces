import { defineConfig, devices } from '@playwright/test';

const myfacesURL = process.env.BASE_URL_MYFACES ?? 'http://localhost:8081/dsfr-faces-showcase/';

export default defineConfig({
  testDir: './tests',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    // docker compose: http://showcase:8080/dsfr-faces-showcase/ ; locally, a server on port 8080
    baseURL: process.env.BASE_URL ?? 'http://localhost:8080/dsfr-faces-showcase/',
    locale: 'fr-FR',
    trace: 'retain-on-failure',
  },
  // Same tests on both Faces implementations: GlassFish 8 / Mojarra (chromium, firefox) and
  // Tomcat 11 / MyFaces (…-myfaces). docker compose sets both URLs; locally, ports 8080 and 8081.
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
    { name: 'firefox', use: { ...devices['Desktop Firefox'] } },
    { name: 'chromium-myfaces', use: { ...devices['Desktop Chrome'], baseURL: myfacesURL } },
    { name: 'firefox-myfaces', use: { ...devices['Desktop Firefox'], baseURL: myfacesURL } },
  ],
});
