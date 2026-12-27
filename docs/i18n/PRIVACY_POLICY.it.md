# Informativa sulla Privacy — DepositLens

**Data di Efficacia:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK  
**URL Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. Memorizzazione Locale Offline-First
DepositLens opera al 100% offline per impostazione predefinita senza account obbligatori o barriere di registrazione. Unità di ispezione, checklist delle stanze, calcoli di ammortamento, tratti di firma e foto di ispezione timbrate sono memorizzati localmente sul dispositivo all'interno dell'archiviazione privata dell'app (database Room, preferenze DataStore e file locali).

## 2. Accesso Fotocamera e Foto Condivise
DepositLens richiede `android.permission.CAMERA` esclusivamente quando si sceglie di fotografare una stanza durante un sopralluogo e accede alle immagini selezionate o condivise tramite Android Share Sheet per calcolare gli hash di prova SHA-256 e applicare filigrane con data/ora visibili.

## 3. Sincronizzazione Cloud Pro Opzionale e Firebase AI Logic
- **Accesso Google opzionale e sincronizzazione Cloud Firestore**: Se si sceglie di accedere tramite Google Credential Manager nelle Impostazioni, i record sono isolati al percorso utente autenticato nel database Firestore denominato `deposit-lens`.
- **Firebase AI Logic (`gemini-2.5-flash`)**: Quando si tocca esplicitamente **Bozza Delta Neutro (IA)** su un piano Pro mentre si è online, i metadati e le foto della stanza selezionata vengono inviati a Firebase AI Logic esclusivamente per generare un riepilogo neutro delle condizioni. Nessun dato viene utilizzato per pubblicità di terze parti.

## 4. Google Play Billing
Gli abbonamenti e gli sblocchi Pro una tantum sono elaborati direttamente da Google Play Billing. Northfield Software LTD non riceve né memorizza i dati della carta di pagamento.

## 5. Cancellazione dei Dati e Contatti
È possibile eliminare qualsiasi unità localmente in qualsiasi momento, disconnettersi nelle Impostazioni o richiedere la cancellazione dei record cloud contattando `maanindersinghsidhu@gmail.com`.
