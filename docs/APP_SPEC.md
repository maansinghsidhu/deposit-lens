# DepositLens (`deposit-lens`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #35 of 150 (Wave 2 · Position #5/30)
- **Package ID:** `com.northfield.depositlens`
- **Google Play Title (`<= 30` chars):** `DepositLens: Move-Out Report`
- **Cluster & Pillar:** `A3` — Mobile Field Services, Property Inspection, Cleaning & Specialty Technicians (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `deposit-lens-eoajs`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `deposit-lens`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Side-by-side move-in vs move-out photo proof and fair deposit deduction reports.
- **Competitor Gap Verified:** Play Store property inspection apps (zInspector, Tap Inspect, Chapps) receive frequent 1-star complaints for locking PDF exports behind per-inspection credits or pricey monthly SaaS tiers, rigid uneditable room checklists, and detached photos when syncing offline basement walkthroughs.
- **Primary ASO Keyword:** `move in move out inspection app`
- **Secondary ASO Keywords:** `rental inspection report`, `security deposit checklist`, `landlord property condition app`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Side-by-Side Diff Timeline & Bottom-Sheet Room Inspector**
- **Design Archetype:** Editorial Ink
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF7F2` · Dark Surface: `#141311`
  - Primary Accent: `#1E3A8A` · Secondary Accent: `#D97706`
- **Typography Pairing:** Newsreader (Display/Section headers) + Inter (Checklists & tabular deduction ledger) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Ghost-overlay camera alignment & interactive split-curtain slider letting landlords drag horizontally across paired move-in and move-out photos of the exact same wall or appliance.
- **Native Android Superpower:** Android Share Sheet & Open-With receiver to import existing tenant walkthrough photos directly into a room slot, plus dynamic App Shortcuts for active turnover units.
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Paired inspection state machine linking baseline Move-In rooms/items to Move-Out audit states (Unchanged, Fair Wear, Tenant Damage, Missing) with immutable photo hash + EXIF/visible timestamp watermark renderer, normal-wear depreciation rules (paint/carpet useful life proration), and itemized security-deposit deduction ledger.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline room-by-room move-in & move-out walkthrough checklist with editable custom rooms
- Side-by-side baseline vs exit photo viewer with automatic visible date/time stamp overlay
- Itemized security deposit deduction & normal wear-and-tear proration calculator
- On-screen landlord & tenant signature pad with offline CSV/text summary export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`depositlens_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`depositlens_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`depositlens_pro_lifetime`): `$59.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) move-in vs move-out photo delta analyzer & neutral report drafter
- Firebase Auth & Named Cloud Firestore sync across landlord, property manager, and maintenance devices
- Court-ready side-by-side PDF condition report with embedded timestamps, signatures, and deduction ledger
- Multi-unit portfolio archive, custom repair cost catalogs, and carpet/paint life depreciation presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Before-vs-after pair condition comparator via Firebase AI Logic (gemini-2.5-flash): compares a move-in photo and move-out photo of the same room item to draft objective, court-neutral condition delta descriptions and separate normal wear-and-tear from repairable damage in structured JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`properties`, `inspections`, `room_comparisons`, `deduction_ledgers`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `e2e-feature-qa`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-create-property-and-move-in-room.yaml`
- `.maestro/02-move-out-diff-and-deposit-ledger.yaml`
- `.maestro/03-signature-capture-and-export.yaml`
