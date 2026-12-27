# DepositLens — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Design Archetype: **Editorial Ink**
DepositLens feels like a legal-grade, archival property inspection ledger crafted by an independent architectural press — warm archival paper surfaces, crisp hairline dividers, authoritative serif headings, and razor-sharp tabular numbers for deposit accounting. Never a generic purple Material template.

## 2. Verified Color System (WCAG AA `>= 4.5:1` Contrast in Light & Dark)
- **Light Mode (Archival Ledger Paper)**:
  - `background` / `surface`: `#FAF7F2` (Warm Paper)
  - `surfaceContainerLow`: `#F4EFE6`
  - `surfaceContainer`: `#EDE7DC`
  - `surfaceContainerHigh`: `#E4DDD0`
  - `onSurface`: `#181613` (Archival Charcoal Ink — `15.9:1` on `#FAF7F2`)
  - `onSurfaceVariant`: `#524D45` (`7.6:1` on `#FAF7F2`)
  - `primary`: `#1E3A8A` (Deep Indigo Ink — `9.8:1` on `#FAF7F2`)
  - `onPrimary`: `#FFFFFF` (`10.3:1` on `#1E3A8A`)
  - `primaryContainer`: `#DCE4F8` / `onPrimaryContainer`: `#0F2157`
  - `secondary`: `#D97706` (Amber Stamp) with `onSecondary`: `#181613` (`6.5:1`)
  - `secondaryContainer`: `#FEF3C7` / `onSecondaryContainer`: `#5C2804` (`10.9:1`)
  - `outline`: `#CFC7B8` / `outlineVariant`: `#DFD8CA`
- **Dark Mode (Night Desk Folio)**:
  - `background` / `surface`: `#141311` (Warm Charcoal)
  - `surfaceContainerLow`: `#1B1916`
  - `surfaceContainer`: `#22201C`
  - `surfaceContainerHigh`: `#2C2924`
  - `onSurface`: `#F5F1EA` (`16.2:1` on `#141311`)
  - `onSurfaceVariant`: `#C8C0B4` (`9.8:1` on `#141311`)
  - `primary`: `#93C5FD` (`10.1:1` on `#141311`) / `onPrimary`: `#0E2356`
  - `primaryContainer`: `#1E3A8A` / `onPrimaryContainer`: `#E0EAFF`
  - `secondary`: `#F59E0B` (`9.0:1` on `#141311`) / `onSecondary`: `#181613`
  - `secondaryContainer`: `#5C2804` / `onSecondaryContainer`: `#FDE68A`
- **Semantic Audit States (always paired with icons + text labels, never color alone)**:
  - `Unchanged`: `#15803D` (Light) / `#4ADE80` (Dark)
  - `FairWear`: `#B45309` (Light) / `#FBBF24` (Dark)
  - `TenantDamage`: `#B91C1C` (Light) / `#F87171` (Dark)
  - `Missing`: `#6D28D9` (Light) / `#C4B5FD` (Dark)
- **Material You Dynamic Color**: Optional toggle in Settings (default `false` so Editorial Ink remains unmistakable).

## 3. Typography Pairing & Tabular Numerals
- **Display & Section Headers**: `Newsreader` (`res/font/newsreader.ttf`, fallback `FontFamily.Serif`)
- **Checklists, Body & Ledger Tables**: `Inter` (`res/font/inter.ttf`, fallback `FontFamily.SansSerif`)
- **Numeric Discipline**: `fontFeatureSettings = "tnum"` applied to every currency deduction, deposit balance, useful-life depreciation percentage, and photo timestamp.
- **Accessibility Scaling**: Verified up to `150%` `fontScale` using flexible `FlowRow` / `Column` wrapping and zero fixed-height text clipping.

## 4. UX Navigation Paradigm & Signature Controls
- **Side-by-Side Diff Timeline & Bottom-Sheet Room Inspector**:
  1. **Turnover Masthead**: Active unit selector, Move-In -> Move-Out progress rail, and live Deposit Held / Deductions / Net Refund summary strip.
  2. **Diff Timeline**: Chronological room cards displaying paired baseline vs move-out state badges, depreciation-adjusted deduction, and quick entry into the interactive diff inspector.
  3. **Bottom-Sheet Room Inspector**: Hosts the custom Compose `Canvas` **Split-Curtain Photo Diff & Ghost-Overlay Alignment Engine** (`CompareCurtainCanvas`) with horizontal drag curtain, ghost-opacity alignment scrubber, audit state selector, useful-life depreciation proration calculator, and Gemini AI neutral delta drafter.
  4. **Deduction Ledger & Signature Pad**: Itemized security deposit statement + dual Landlord/Tenant `Canvas` signature capture + CSV/Text/PDF export.
  5. **Settings, Pro & Sync Sheet**: Play Billing v8 tiers, optional Google Credential Manager + tenant-locked Firestore sync, dynamic color, and depreciation presets.
- **Tactile Micro-Interactions**: `HapticFeedbackType.TextHandleMove` when dragging the split-curtain handle across center/edges, `HapticFeedbackType.LongPress` on audit state lock-in, and smooth `AnimatedContent` numeric transitions.

## 5. Native Android Superpowers
1. **Android Share Sheet & Open-With Receiver (`ACTION_SEND` / `ACTION_SEND_MULTIPLE` for `image/*`)**: Import tenant walkthrough photos directly into a target unit & room slot (Move-In or Move-Out), computing immutable SHA-256 hash and rendering an EXIF/visible timestamp watermark.
2. **Dynamic App Shortcuts (`ShortcutManagerCompat`)**: Surface active turnover units directly from the launcher long-press menu alongside static shortcuts for new unit setup and deposit ledger review.
3. **Jetpack Glance Home Screen Widget**: Shows active turnover units, pending move-out audits, and net refundable deposit balance at a glance.
