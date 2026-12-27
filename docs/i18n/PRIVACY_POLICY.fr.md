# Politique de confidentialité — DepositLens

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**URL en ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. Stockage local hors ligne
DepositLens fonctionne 100 % hors ligne par défaut, sans mur de compte obligatoire. Les unités d'inspection, listes de pièces, calculs de décote, signatures et photos horodatées sont stockés localement sur votre appareil dans le stockage privé de l'application (base de données Room, préférences DataStore et fichiers locaux).

## 2. Accès à l'appareil photo et aux photos partagées
DepositLens demande `android.permission.CAMERA` uniquement lorsque vous choisissez de photographier une pièce, et accède aux images partagées pour calculer les hachages SHA-256 et appliquer des filigranes temporels.

## 3. Synchronisation Cloud Pro optionnelle et IA Firebase
- **Connexion Google optionnelle et synchro Cloud Firestore** : Si vous choisissez de vous connecter via Google Credential Manager dans les Paramètres, vos enregistrements sont isolés sur votre chemin utilisateur authentifié dans la base de données `deposit-lens`.
- **IA Firebase (`gemini-2.5-flash`)** : Lorsque vous appuyez explicitement sur **Rédiger un delta neutre (IA)** sur le plan Pro en étant en ligne, les métadonnées et photos sélectionnées sont envoyées à l'IA Firebase uniquement pour générer un résumé neutre. Aucune donnée n'est utilisée à des fins publicitaires.

## 4. Google Play Billing
Les abonnements et achats Pro uniques sont traités directement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte bancaire.

## 5. Suppression des données et contact
Vous pouvez supprimer n'importe quelle unité localement à tout moment, vous déconnecter dans les Paramètres ou demander la suppression des données Cloud en contactant `maanindersinghsidhu@gmail.com`.
