# DepositLens — Einzug- vs. Auszugsabnahme & Kautionsprotokoll

**DepositLens** (`com.northfield.depositlens`) ist eine offline-fähige Android-App für Wohnungsabnahmen und Kautionsabrechnungen, entwickelt mit Kotlin, Jetpack Compose, Material 3, Room, DataStore und Jetpack Glance.

## Hauptfunktionen
- **Seite-an-Seite Vergleich & Raum-Inspektor**: Organisieren Sie Räume nach Einheit und vergleichen Sie den Einzugszustand mit der Auszugsprüfung (`Unverändert`, `Normale Abnutzung`, `Mieterschaden`, `Fehlt`).
- **Geteilter Schieberegler & Geister-Überlagerung**: Horizontal über Fotos ziehen und Überlagerungs-Deckkraft für präzise Wand- und Geräteausrichtung anpassen.
- **Abschreibungs-Engine für normale Abnutzung**: Automatische Nutzungsdauer-Berechnung für Innenanstrich (3 J.), Teppich & Unterlage (5 J.), Armaturen (7 J.), Geräte (10 J.) und Grundreinigung.
- **Unveränderliche Nachweissiegel**: Berechnet SHA-256 Foto-Hashes und bettet EXIF- / sichtbare Zeitstempelwasserzeichen ein.
- **Duales Unterschriftenfeld für Vermieter & Mieter + Exporte**: Kostenlose Offline-CSV- (formelsicher) und Text-Zusammenfassungsexporte, gerichtsfeste Pro-PDF-Berichte, Firebase KI-Logik (`gemini-2.5-flash`) für neutrale Delta-Entwürfe und optionaler Cloud-Sync.
- **Native Android-Integration**: Android Share Sheet Empfänger, dynamische App-Verknüpfungen für aktive Einheiten und Jetpack Glance Startbildschirm-Widget.

## Entwickler & Support
- **Unternehmen**: Northfield Software LTD (89 Queens Head Road, Birmingham, UK)
- **Support**: `maanindersinghsidhu@gmail.com`
- **Datenschutzrichtlinie**: [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md)
