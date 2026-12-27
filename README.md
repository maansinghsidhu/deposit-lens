# DepositLens — Move-In vs Move-Out Inspection & Security Deposit Ledger

**DepositLens** (`com.northfield.depositlens`) is an offline-first Android property inspection and security deposit accounting app built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and Jetpack Glance.

## Key Capabilities
- **Side-by-Side Diff Timeline & Bottom-Sheet Room Inspector**: Organize rooms by unit and compare Move-In baseline vs Move-Out audit states (`Unchanged`, `Fair Wear`, `Tenant Damage`, `Missing`).
- **Interactive Split-Curtain & Ghost-Overlay Canvas**: Drag horizontally across paired room photos and adjust ghost-overlay opacity for precise wall and appliance alignment.
- **Normal-Wear Depreciation Engine**: Automatic useful-life proration for Interior Paint (3 yr), Carpet & Pad (5 yr), Fixtures (7 yr), Appliances (10 yr), and unprorated cleaning/key charges.
- **Immutable Evidence Stamping**: Computes SHA-256 photo digests and embeds EXIF/visible timestamp watermarks on imported or captured photos.
- **Dual Landlord & Tenant Signature Pad + Exports**: Free offline CSV (formula-injection safe) and text summary exports, plus Pro Court-Ready PDF reports, Firebase AI Logic (`gemini-2.5-flash`) neutral delta drafting, and optional multi-device tenant-scoped Firestore sync.
- **Native Android Integration**: Android Share Sheet / Open-With image receiver, Dynamic App Shortcuts for active turnover units, and Jetpack Glance Home Screen Widget.

## Developer & Support
- **Company**: Northfield Software LTD (89 Queens Head Road, Birmingham, UK)
- **Support**: `maanindersinghsidhu@gmail.com`
- **Privacy Policy**: [PRIVACY_POLICY.md](PRIVACY_POLICY.md)
