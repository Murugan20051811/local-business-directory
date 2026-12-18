import { defineConfig } from "@playwright/test";

const baseURL = "http://127.0.0.1:4179";

export default defineConfig({
  testDir: "./e2e",
  use: {
    baseURL,
    browserName: "chromium",
    channel: "msedge",
    headless: true,
    viewport: { width: 360, height: 800 },
  },
  webServer: {
    command: "npm run dev -- --host 127.0.0.1 --port 4179 --bypass-lock",
    url: baseURL,
    reuseExistingServer: false,
    env: { VITE_API_BASE_URL: `${baseURL}/api/v1` },
  },
});
