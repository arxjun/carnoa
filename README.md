Carnoa
Carnoa is a native Android e-commerce app built with Kotlin and Jetpack Compose for selling small-batch artisanal pickles, chutneys, infused oils, and gourmet pantry preserves. It includes separate Customer and Admin portals, a local checkout flow with payment validation and masking, live 5-step order tracking, and on-device persistence.
Features
Authentication & Role-Based Portals:
Customer sign up and sign in (persisted via Jetpack DataStore).
One-time first-run Admin Portal setup to claim store owner credentials, then locked to standard Admin Sign In.
Strict role separation between Customer and Admin navigation shells.
Customer Storefront:
Pre-seeded with 8 artisanal products across Pickles, Chutneys & Relishes, Infused Oils, and Pantry Preserves.
Search by name, description, or ingredients, plus category and spice-level (Mild, Medium, Fiery) filters.
Product detail screen with tasting notes, clean ingredients, ratings, stock count, and quantity selector.
Shopping cart with free cold-chain delivery progress bar (free over $35.00, otherwise $4.90), 5% estimated tax, and live totals.
Account profile with auto-saved delivery address, order count, and sign-out / portal switching.
Checkout & Payment Gateway Flow:
Delivery address form and optional drop-off notes.
Supports Credit / Debit Card (brand detection for Visa/Mastercard/Amex/RuPay, formatting, Luhn check, expiry & CVV checks), UPI (name@bank validation), and Cash on Delivery (COD).
Generates an order confirmation receipt with order code (CRN-XXXXXX), gateway reference (GW-*), and masked payment label. (Payment authorization is simulated locally—no live external payment processor is connected.)
Live Order Tracking:
Order history list and detailed 5-step fulfillment timeline (Order Placed → Packing & Sealing → Quality Checked & Dispatched → Out for Delivery → Delivered).
Timestamped tracking activity log, courier details, and itemized receipt.
Admin Portal:
Live KPI cards for Revenue, Active Orders, Catalog SKUs, and Low Stock alerts.
Full product CRUD (add, edit, quick +10 Stock restock, delete) and featured storefront toggle.
Order fulfillment queue filtered by All, Active, or Delivered, with one-tap status progression or custom courier/note edits.
Security & Tech Stack
Security: Salted PBKDF2WithHmacSHA256 password hashing with constant-time verification, in-memory-only card/CVV validation (only masked labels and references are stored), no hardcoded admin credentials, and atomic Room checkout transactions.
Stack: Kotlin, Jetpack Compose, Material 3 (light/dark + adaptive NavigationBar/NavigationRail), Playfair Display & Plus Jakarta Sans bundled fonts, Navigation Compose, Room (SQLite via KSP), Preferences DataStore, and Coroutines/Flow.
Storage: Strictly local on-device (carnoa_pantry.db and carnoa_session) since cloud Firebase setup was declined.
