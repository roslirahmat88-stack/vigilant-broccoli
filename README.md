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
