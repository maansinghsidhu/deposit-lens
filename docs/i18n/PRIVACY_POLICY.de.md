# Datenschutzrichtlinie — DepositLens

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse:** 89 Queens Head Road, Birmingham, UK  
**Online-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. Lokale Offline-Speicherung
DepositLens funktioniert standardmäßig zu 100 % offline ohne obligatorischen Kontonotwendigkeit. Inspektionseinheiten, Raumlisten, Abschreibungsberechnungen, Unterschriften und gestempelte Fotos werden lokal auf Ihrem Gerät im privaten App-Speicher gespeichert (Room-Datenbank, DataStore-Einstellungen und lokale Dateien).

## 2. Kamera- und Fotozugriff
DepositLens fordert `android.permission.CAMERA` nur an, wenn Sie während einer Abnahme ein Foto aufnehmen, und greift auf von Ihnen geteilte Bilder zu, um SHA-256 Hashes und Zeitstempelwasserzeichen zu berechnen.

## 3. Optionaler Pro Cloud-Sync & Firebase KI-Logik
- **Optionaler Google-Login & Cloud Firestore Sync**: Wenn Sie sich über den Google Credential Manager in den Einstellungen anmelden, werden Ihre Datensätze in Ihrem authentifizierten Benutzerpfad unter der `deposit-lens` Datenbank isoliert.
- **Firebase KI-Logik (`gemini-2.5-flash`)**: Wenn Sie im Pro-Modus aktiv auf **Neutralen Delta-Entwurf (KI)** tippen, werden die Metadaten und Fotos an die Firebase KI-Logik gesendet, um eine neutrale Zustandszusammenfassung zu erstellen. Es werden keine Daten für Werbung Dritter verwendet.

## 4. Google Play Billing
Abonnements und einmalige Pro-Freischaltungen werden direkt über Google Play Billing abgewickelt. Northfield Software LTD erhält oder speichert niemals Ihre Zahlungskartendaten.

## 5. Datenlöschung & Kontakt
Sie können jede Einheit jederzeit lokal löschen, sich in den Einstellungen abmelden oder die Löschung von Cloud-Daten per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.
