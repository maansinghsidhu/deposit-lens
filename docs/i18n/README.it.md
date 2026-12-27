# DepositLens — Guida all'Ispezione d'Ingresso/Uscita e Registro Cauzioni

**DepositLens** (`com.northfield.depositlens`) è un'applicazione Android offline-first per l'ispezione immobiliare e la contabilità dei depositi cauzionali, sviluppata con Kotlin, Jetpack Compose, Material 3, Room, DataStore e Jetpack Glance.

## Funzionalità Principali
- **Cronologia Diff Affiancata & Ispettore Stanze**: Organizza le stanze per unità e confronta lo stato di baseline all'ingresso con l'audit d'uscita (`Invariato`, `Usura Normale`, `Danno Inquilino`, `Mancante`).
- **Canvas Interattivo a Tendina & Overlay Fantasma**: Trascina orizzontalmente sulle foto abbinate della stanza e regola l'opacità dell'overlay fantasma per un preciso allineamento di pareti ed elettrodomestici.
- **Motore di Ammortamento per Normale Usura**: Prorata automatica della vita utile per Pittura Interni (3 anni), Moquette e Sottofondo (5 anni), Infissi (7 anni), Elettrodomestici (10 anni) e spese di pulizia/chiavi non soggette a prorata.
- **Timestamp e Impronte SHA-256 Immutabili**: Calcola i digest fotografici SHA-256 e incorpora filigrane con data/ora visibili sulle foto importate o catturate.
- **Doppio Pad per Firme Locatore & Inquilino + Esportazioni**: Esportazioni CSV offline gratuite (sicure da iniezione di formule) e riepilogo in testo semplice, oltre a report PDF pronti per il tribunale Pro, Firebase AI Logic (`gemini-2.5-flash`) per bozze delta neutre e sincronizzazione Firestore cloud multi-dispositivo opzionale.
- **Integrazione Nativa Android**: Ricevitore immagini Android Share Sheet / Apri con, Scorciatoie app dinamiche per unità di turnover attive e widget schermata iniziale Jetpack Glance.

## Sviluppo e Supporto
- **Azienda**: Northfield Software LTD (89 Queens Head Road, Birmingham, UK)
- **Supporto**: `maanindersinghsidhu@gmail.com`
- **Informativa sulla Privacy**: [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md)
