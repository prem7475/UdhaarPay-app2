# UdhaarPay — Roadmap / TODO (incremental)

This repo is a **mock-first** Jetpack Compose + Room prototype. The goal is to implement the features below **step-by-step** while keeping all user actions recorded in **Passbook (Transactions)**.

## Phase 0 — Payment Ledger (foundation)

- [ ] Define a single “passbook entry” contract for **every** money movement:
  - UPI send/request/receive
  - QR payments (merchant + non-merchant)
  - NFC card payments
  - Bank account credit/debit (add/withdraw)
  - Wallet credit/debit
  - Debt (money lent/borrowed) events
- [ ] Ensure the Transactions (Passbook) screen shows **debit vs credit** correctly for all entries.
- [ ] Ensure Expense analytics exclude credits from “spent” totals (or show an explicit net/cashflow toggle).

## Phase 1 — NFC (UI + rules)

- [ ] NFC screen: premium card stack + “ready to tap” stage.
- [ ] NFC pay: **payment animation** (tap → processing → success), then write entry to Passbook + Expenses.
- [ ] Card rules:
  - RuPay/Visa/Mastercard **can be used for NFC**.
  - **Only RuPay** can be used as a UPI funding instrument (“RuPay on UPI”).

## Phase 2 — Bank Accounts / Cards / Wallets

- [ ] Bank accounts: add/remove (already present).
- [ ] Bank accounts: **add money** (credit) + **withdraw** (debit) with confirmation.
- [ ] Cards: add/remove (already present).
- [ ] Cards: enforce “UPI linked” only when card type is **RuPay**.
- [ ] Wallets: add/remove/default (already present).
- [ ] Wallets: add/withdraw + passbook entries.

## Phase 3 — Scan QR & Pay (merchant vs non-merchant)

Business rules (prototype):

- Merchant QR:
  - Allow: **RuPay card (UPI)**, Bank account, Wallet, UPI Lite
- Non-merchant QR:
  - Allow: Bank account, Wallet, UPI Lite

TODO:
- [ ] Parse UPI QR payload (`upi://pay?...`) into a structured model.
- [ ] Detect merchant QR (e.g., presence of `mc=` / merchant code).
- [ ] Payment method picker that follows the rules above.
- [ ] On pay: write Passbook + Expenses (and update balances where applicable).

## Phase 4 — “Debt Screen” as Expense Tracker + Reminders

- [ ] Keep current “Debt tracker” (given/taken) for lending/borrowing.
- [ ] Add an “Expense tracker / Net worth” screen:
  - Categories:
    1) Housing & Utilities
    2) Transportation
    3) Food & Daily Living
    4) Shopping & Lifestyle
    5) Health & Wellness
    6) Savings & Debt
    7) Miscellaneous
  - Breakdown: where user spends most (top categories, monthly chart).
  - Reminders:
    - Budget exceeded / balance near zero
    - Credit card due date near
    - Pending “lent” money due date reminders

## Phase 5 — In-app Browser (Tickets shortcuts)

- [x] Add an in-app WebView screen + deep links:
  - Trains → IRCTC website
  - Movies → BookMyShow
  - Bus → RedBus / Zingbus
  - Flights → Skyscanner

## Phase 6 — Investing (in-app only, paper trading)

Target experience:
- [x] Investing home with:
  - [x] Real-time scrolling “news cards” (RSS prototype)
  - [x] Forums: stock-specific discussion boards (Firebase sync via anonymous auth; falls back to local)
  - [x] Tools: Nifty 50 heatmap, Bank heatmap, FII/DII, option chain (opened in-app)
  - [x] Paper trading: start balance **₹10,00,000**, simulated orders (mock + live quotes toggle, RSI auto-strategy)
- [x] Simulator architecture (no real trades) — prototype:
  - [x] Market Data Fetcher (poll) — Yahoo best-effort
  - [x] Time-series storage (in-memory)
  - [x] Indicators engine (RSI)
  - [x] Strategy engine (auto RSI)
  - [x] Order engine (simulation)
  - [x] Portfolio manager (PnL/holdings)

---

## Progress log

- 2026-03-26:
  - [x] NFC animation improvements + passbook writes
  - [x] Bank add/withdraw writes passbook
  - [x] QR scan pay method rules + passbook writes
  - [x] Debt screen: balances + reminders + spending + lending
  - [x] In-app browser + Tickets shortcuts (IRCTC/BookMyShow/RedBus/Zingbus/Skyscanner)
  - [x] Invest hub: RSS news + forums (Firebase sync) + tools + paper trading (live toggle + auto RSI)
