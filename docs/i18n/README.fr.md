# DepositLens — État des lieux et registre de dépôt de garantie

**DepositLens** (`com.northfield.depositlens`) est une application Android d'inspection immobilière et de comptabilité de dépôt de garantie fonctionnant 100 % hors ligne, développée avec Kotlin, Jetpack Compose, Material 3, Room, DataStore et Jetpack Glance.

## Fonctionnalités clés
- **Chronologie comparative et inspecteur de pièces** : Organisez les pièces par unité et comparez l'état d'entrée à l'état de sortie (`Inchangé`, `Usure normale`, `Dégradation locataire`, `Manquant`).
- **Écran de séparation et calque fantôme** : Faites glisser horizontalement les photos et ajustez l'opacité pour un alignement précis des murs et équipements.
- **Moteur de décote pour usure normale** : Prorata automatique de la durée de vie pour la peinture intérieure (3 ans), la moquette (5 ans), les équipements (10 ans) et les frais de nettoyage.
- **Horodatage d'évidences immuables** : Calcule les hachages SHA-256 des photos et intègre des filigranes EXIF/visibles.
- **Double écran de signature et exports** : Exports CSV (sécurisés) et texte hors ligne, rapports PDF judiciaires Pro, rédaction de deltas neutres par IA Firebase (`gemini-2.5-flash`) et synchro Firestore optionnelle.
- **Intégration Android native** : Réception de partage d'images, raccourcis d'application dynamiques et widget d'écran d'accueil Jetpack Glance.

## Développeur et support
- **Société** : Northfield Software LTD (89 Queens Head Road, Birmingham, Royaume-Uni)
- **Support** : `maanindersinghsidhu@gmail.com`
- **Politique de confidentialité** : [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md)
