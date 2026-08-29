# 🌱 Waste2Harvest (Android Application)

**Waste2Harvest** is a modern, premium Android startup application built with **Kotlin, Jetpack Compose, and Material 3**. It establishes a circular bio-economy platform that connects waste providers, collectors, fertilizer producers, and farmers.

---

## 🚀 App Architecture & Tech Stack

- **Language**: Kotlin 1.9.24 / JVM 17
- **UI Toolkit**: Jetpack Compose + Material 3
- **Design System**: Forest Green (`#1B4332`), Fresh Green (`#2D6A4F`, `#52B788`), Cream Background (`#F7F9F6`), and Solar Earth accents
- **Architecture**: MVI/MVVM pattern with Reactive StateFlow repository (`Waste2HarvestRepository`)
- **Navigation**: Jetpack Navigation Compose (`androidx.navigation:navigation-compose`)
- **Target SDK**: Android 34 (Android 14) / Min SDK: 24 (Android 7.0)

---

## 📱 Comprehensive User Flow & Role Features

```mermaid
graph TD
    A[Splash Screen] --> B[Onboarding Carousel]
    B --> C[Login / Register]
    C --> D[Role Selection Screen]
    D --> E[Interactive Dashboard]
    E --> F[🌾 Farmer Hub]
    E --> G[🗑️ Waste Provider Hub]
    E --> H[🚚 Waste Collector Hub]
    E --> I[🏭 Fertilizer Producer Hub]
    E --> J[🛡️ Admin Command Center]
```

### 1. 🌾 Farmer Experience
- **Home Dashboard**: Soil health advisories, active delivery trackers, quick stats, and recommended bio-fertilizers.
- **Marketplace**: Live search, category chips (Compost, Vermicompost, Organic Manure, Bio-Fertilizer), sorting filters, and product grid.
- **Product Details**: N-P-K nutrient breakdown, suitable crops, organic certification badges, and quantity stepper.
- **Cart & Checkout**: Delivery address management, promo subsidy codes (`GREENBIO100`), payment methods (UPI, COD, Green Credits), and instant order placement.
- **Order Tracking**: Vertical live tracking timeline (Confirmed → Packed → Dispatched → Out for Delivery → Delivered) with electric driver contact.
- **Profile**: Farm land acreage, soil organic carbon index, green reward credits, and role switcher.

### 2. 🗑️ Waste Provider Experience
- **Dashboard**: Track total biowaste recycled (kg), CO₂ emissions prevented, and redeemable green reward points.
- **Schedule Pickup**: 5-step intuitive form to select waste type (Kitchen scraps, crop residue, animal manure, food processing waste), input weight presets, choose date & time slots, and calculate green credits live.
- **Track Request**: End-to-end lifecycle tracker from request logging to factory drop-off.

### 3. 🚚 Waste Collector Experience
- **Routes Dashboard**: Daily route targets, EV battery levels, and segregated tabs (Pending, Assigned Route, History).
- **Interactive Routing & Confirmation**: Distance/ETA previews, GPS navigation mockups, and "Weigh & Confirm Pickup" scale modal.

### 4. 🏭 Fertilizer Producer Experience
- **Plant Dashboard**: Incoming raw waste storage, active decomposition batches, and inventory levels.
- **Decomposition Batch Manager**: 5-phase scientific progress tracker (Shredding → Fermentation → Curing → Granulation → Ready) with temperature and moisture gauges.
- **Add Product to Marketplace**: Form to publish custom organic formulations directly to farmers.

### 5. 🛡️ Platform Admin Experience
- **Command Center**: High-level platform KPIs (Total Waste Diverted, Organic Fertilizer Output, Turnover, Carbon Offset).
- **Audits & User Management**: Stakeholder directory across all 5 roles, waste stream logs, and marketplace order tracking.

---

## 🛠️ How to Run the Project

1. Open **Android Studio** (Hedgehog, Iguana, Jellyfish, Koala or newer).
2. Choose **Open Project** and select `c:\waste2harvest`.
3. Allow Gradle to sync dependencies automatically.
4. Run on an Android Emulator or physical device (API 24+).
