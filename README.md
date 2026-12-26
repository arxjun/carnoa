
# Carnoa

**A native Android store for small-batch pickles, chutneys, infused oils and gourmet pantry preserves.**

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-757575?logo=materialdesign&logoColor=white)

Carnoa is built with Kotlin and Jetpack Compose. It has separate Customer and Admin portals, a local checkout flow with payment validation and masking, five-step order tracking and on-device persistence.

> **Note:** Payment authorization is simulated locally. No live payment processor is connected and no money is charged.

## Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Tech Stack](#tech-stack)
- [Security](#security)
- [Data Storage](#data-storage)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [Limitations](#limitations)
- [Author](#author)
- [License](#license)

## Features

### Authentication and roles

- Customer sign-up and sign-in, with the session persisted through Jetpack DataStore
- One-time, first-run Admin setup to claim store owner credentials, followed by standard Admin sign-in only
- Strict separation between the Customer and Admin navigation shells

### Customer storefront

- Eight pre-seeded products across Pickles, Chutneys & Relishes, Infused Oils and Pantry Preserves
- Search by name, description or ingredient
- Category and spice-level (Mild, Medium, Fiery) filters
- Product pages with tasting notes, ingredients, ratings, stock count and quantity selector
- Cart with live totals, 5% estimated tax and a free cold-chain delivery progress bar (free over $35.00, otherwise $4.90)
- Profile with auto-saved delivery address, order count, sign-out and portal switching

### Checkout

- Delivery address form with optional drop-off notes
- **Card:** Visa, Mastercard, Amex and RuPay detection, formatting, Luhn, expiry and CVV checks
- **UPI:** `name@bank` format validation
- **Cash on Delivery**
- Receipt with order code (`CRN-XXXXXX`), gateway reference (`GW-*`) and masked payment label

### Order tracking

Order history, itemized receipts, courier details, a timestamped activity log and a five-step timeline:

`Order Placed` → `Packing & Sealing` → `Quality Checked & Dispatched` → `Out for Delivery` → `Delivered`

### Admin portal

- KPI cards for Revenue, Active Orders, Catalog SKUs and Low Stock alerts
- Add, edit and delete products, quick **+10 Stock** restock and featured toggle
- Fulfillment queue filtered by All, Active or Delivered
- One-tap status progression, or custom courier and note edits

## Screenshots

<!-- Add images to a docs/screenshots folder, then uncomment and update this table.

| Storefront | Product | Checkout | Admin |
|---|---|---|---|
| ![Storefront](docs/screenshots/storefront.png) | ![Product](docs/screenshots/product.png) | ![Checkout](docs/screenshots/checkout.png) | ![Admin](docs/screenshots/admin.png) |
-->

_Screenshots coming soon._

## Tech Stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 (light and dark themes) |
| Adaptive layout | NavigationBar / NavigationRail |
| Navigation | Navigation Compose |
| Database | Room (SQLite, KSP) |
| Preferences | Preferences DataStore |
| Async | Coroutines and Flow |
| Typography | Playfair Display, Plus Jakarta Sans (bundled) |

## Security

- Passwords are salted and hashed with `PBKDF2WithHmacSHA256` and verified in constant time
- Full card numbers and CVVs are held in memory for validation only; just masked labels and references are stored
- No hardcoded admin credentials
- Checkout runs as an atomic Room transaction

## Data Storage

All data stays on the device. There is no cloud backend.

| Store | Purpose |
|---|---|
| `carnoa_pantry.db` | Room database |
| `carnoa_session` | DataStore session |

## Getting Started

### Prerequisites

- A recent stable version of Android Studio
- An Android emulator or physical device

### Installation

```bash
git clone https://github.com/arxjun/carnoa.git
```

1. Open the `carnoa` folder in Android Studio.
2. Wait for Gradle sync to finish.
3. Select a device and click **Run**.

## Usage

**As the store owner:** open the Admin Portal on first run and create your credentials. Later visits use the normal Admin sign-in.

**As a customer:** sign up, browse the catalog, add items to the cart, check out and follow the order in your history.

## Limitations

- Payments are simulated
- Accounts, products and orders exist only on one device, so nothing syncs between phones
- The first person to complete Admin setup on an installation becomes its owner

## Author

**Arjun A** · [GitHub](https://github.com/arxjun)

## License

No license has been chosen yet.
