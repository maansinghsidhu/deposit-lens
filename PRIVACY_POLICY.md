# Privacy Policy — DepositLens

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Online URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. Offline-First Local Storage
DepositLens operates 100% offline by default with no mandatory account or sign-up wall. Inspection units, room checklists, depreciation calculations, signature strokes, and stamped inspection photos are stored locally on your device inside private app storage (Room database, DataStore preferences, and local files).

## 2. Camera & Shared Photo Access
DepositLens requests `android.permission.CAMERA` solely when you choose to photograph a room during a walkthrough, and accesses images you explicitly select or share via the Android Share Sheet to compute SHA-256 evidence hashes and apply visible date/time watermarks.

## 3. Optional Pro Cloud Sync & Firebase AI Logic
- **Optional Google Sign-In & Cloud Firestore Sync**: If you choose to sign in via Google Credential Manager in Settings, your records are isolated to your authenticated user path under the `deposit-lens` tenant and named Firestore database.
- **Firebase AI Logic (`gemini-2.5-flash`)**: When you explicitly tap **Draft Neutral Delta (AI)** on a Pro plan while online, the selected room pair metadata and photos are sent to Firebase AI Logic solely to generate a neutral condition summary. No data is used for third-party advertising.

## 4. Google Play Billing
Subscriptions and one-time Pro unlocks are processed directly by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 5. Data Deletion & Contact
You can delete any unit locally at any time, sign out in Settings, or request cloud record deletion by contacting `maanindersinghsidhu@gmail.com`.
