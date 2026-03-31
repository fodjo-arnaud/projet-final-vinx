[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/SqkHegRy)
# TodoApp - Projet d'Évolution Android

Cette application est le résultat de la refactorisation et de l'évolution d'une application TODO de base vers une architecture moderne et robuste, suivant les principes du Clean Architecture et du Material Design 3.

## 👥 Développeurs
Ce projet a été réalisé par :
- **FODJO KOUABENAN ARNAUD JUNIOR**
- **SOUAGA AMENAN MAURELLE PRISCA**

---

## 🎯 Objectif du Projet
L'objectif était de transformer une application simple en une solution professionnelle intégrant :
- Une architecture **MVVM**.
- La gestion de sources de données multiples.
- Des fonctionnalités avancées (GPS, Photo, Notifications).
- Une couverture par des **tests unitaires**.

---

## 🚀 Fonctionnalités Implémentées

### 1. Architecture & Data Management
- **MVVM & Flow** : Séparation stricte de la logique métier. Utilisation de `StateFlow` pour une UI réactive.
- **Pattern Repository** : Abstraction totale des sources de données.
- **Sources de données interchangeables** : Un menu dans la barre d'outils (Toolbar) permet de basculer dynamiquement entre :
    - **InMemory** : Stockage temporaire en mémoire vive.
    - **Room** : Persistance locale SQLite (stocke aussi les chemins des photos).
    - **Firestore** : Synchronisation Cloud en temps réel via Firebase.

### 2. Fonctionnalités Avancées
- **Multimédia** : Ajout de photos aux tâches (conservées en **local** uniquement pour respecter la vie privée).
- **Localisation** : Attribution de coordonnées GPS et affichage sur une carte interactive (OSM).
- **Notifications & Rappels** : Utilisation de **WorkManager** pour alerter l'utilisateur avant l'échéance d'une tâche (`dueDate`).
- **Partage** : Export complet de la tâche (texte + photos jointes) par email via un `FileProvider` sécurisé.
- **Internationalisation** : Support complet du Français et de l'Anglais via les ressources `strings.xml`.
- **Mode Sombre** : Support natif du thème sombre (Dark Mode).
- **Recherche & Deeplinks** : Filtrage dynamique des tâches et accès direct via URL (`todoapp://task/{id}`).

---

## 🧪 Tests Unitaires
La qualité de l'application est garantie par des tests unitaires (JUnit/MockK/Turbine) :
- **ViewModel Tests** : Validation de la logique de présentation et des changements d'état de l'interface.
- **Repository Tests** : Vérification de la cohérence des données entre les différentes sources.

---

## 🛠️ Test des Deeplinks
Pour tester l'ouverture directe d'une tâche via ADB :
1. Configurez le **PATH** vers vos `platform-tools` Android.
2. Ouvrez une invite de commande en **mode Administrateur**.
3. Exécutez la commande suivante :
   ```bash
   adb shell am start -W -a android.intent.action.VIEW -d "todoapp://task/VOTRE_ID_DE_TACHE" com.example.todoapp
   ```
![Preuve du test Deeplink](img.png)

---

## 🛠️ Stack Technique
- **UI** : Jetpack Compose (Material 3)
- **Base de données** : Room (KSP support)
- **Backend** : Firebase Firestore
- **Tâches de fond** : WorkManager
- **Images** : Coil
- **Localisation** : Play Services Location & Osmdroid

---

## 📝 Configuration
1. Ajouter le fichier `google-services.json` dans le dossier `app/`.
2. L'application cible le SDK 34 et utilise Kotlin 2.1.0 avec Room 2.7.0-alpha11.

---
*Projet réalisé dans le cadre de l'évolution de l'application TODO.*
