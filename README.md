# Portfolio Tracker

A single-file HTML dashboard that consolidates holdings from multiple brokers into one view, with live prices, cost basis, and P&L.

## Use it

Open `index.html` in any browser. No build step, no server required.

- **Add a holding**: symbol, broker, shares, purchase price. Add the same symbol under different brokers and it still rolls up correctly in the totals and allocation charts, while staying broken out per-broker in the table.
- **Live prices**: open Settings and paste a free [Finnhub](https://finnhub.io) API key (Dashboard → API keys). Prices refresh on demand or automatically on an interval you set. Without a key, edit the price inline per row and everything (value, P&L) still computes from that.
- **Dashboard**: total value, cost basis, P&L ($ and %), and allocation donuts by holding and by broker.
- **Export/import**: CSV for spreadsheets, JSON for backup/restore between browsers.

All data (holdings, prices, your API key) is stored only in `localStorage` in your browser — nothing is sent anywhere except live price lookups to Finnhub.

Assumes all holdings are USD-denominated equities/ETFs (no FX conversion).

## Install it as an app on your phone

This is a Progressive Web App: it has a manifest, icons, and a service worker for offline use. To install:

1. **Turn on GitHub Pages** for this repo (one-time): Settings → Pages → Source: "Deploy from a branch" → Branch: `claude/portfolio-tracker-dashboard-d30hu5` / `(root)` → Save. It'll be live in a minute or two at `https://roslirahmat88-stack.github.io/vigilant-broccoli/`.
2. On your **Android** phone, open that URL in Chrome and tap **Install app** (or the ⋮ menu → "Install app" / "Add to Home Screen"). Chrome creates a real installed app icon — full-screen, no browser bar, works offline.
3. On **iPhone**, open the URL in Safari, tap the Share icon, then **Add to Home Screen**.

Once merged to your default branch, re-point the Pages source there so the link doesn't depend on this feature branch.
