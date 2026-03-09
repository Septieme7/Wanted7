# 🕶️ Wanted v7.0 🕶️
### *Système de Traçage de Haute Sécurité pour la Matrice*

Bienvenue dans l'outil ultime de gestion des fugitifs. **Wanted7** n'est pas qu'une simple application de liste ; c'est un terminal sécurisé permettant de répertorier, localiser et analyser les anomalies du système (les cibles).

> [!IMPORTANT]
> **🐤 Pensée spéciale à JC 🐤** : Sans lui, cette application ne serait qu'un amas de code binaire sans âme. Le poussin veille sur la Matrice. 🐤🐤🐤

---

## 📚 Guides de Reconstruction
Pour recréer ce projet de A à Z, suivez nos guides interactifs :
1. [📘 **Partie 1 : Architecture & UI**](Wanted7_Guide_Partie1.html) - Setup, Gradle, Manifest et Layouts de base.
2. [📗 **Partie 2 : Persistance & Logique**](Wanted7_Guide_Partie2.html) - Room Database, Adapters et ViewModel.
3. [📙 **Partie 3 : Finalisation & Médias**](Wanted7_Guide_Partie3.html) - Caméra, Galerie, Zoom et Déploiement.

---

## 📑 Sommaire
1. [🚀 Démarrage Rapide](#-démarrage-rapide)
2. [✨ Fonctionnalités Principales](#-fonctionnalités-principales)
3. [🛠️ Architecture Technique](#-architecture-technique)
4. [📸 Gestion Avancée des Médias](#-gestion-avancée-des-médias)
5. [🤫 Le Secret de JC (Easter Egg)](#-le-secret-de-jc-easter-egg)
6. [🎨 Design & Effets Visuels](#-design--effets-visuels)

---

## 🚀 Démarrage Rapide

1. **Initialisation** : À l'ouverture, admirez le **Splash Screen** où JC 🐤 s'expanse pour vous ouvrir les portes du système.
2. **Ajout** : Utilisez le bouton `+` pour créer une nouvelle cible. Le système génère automatiquement un dossier biographique et des agences de poursuite (FBI, CIA, Sector 9...).
3. **Navigation** : Cliquez sur une carte pour entrer dans le dossier détaillé.

---

## ✨ Fonctionnalités Principales

### 📋 Gestion de la Liste (Main)
*   **Drag & Drop** : Maintenez une cible et faites-la glisser pour réorganiser vos priorités de traque. La position est sauvegardée en temps réel.
*   **Tri Alphabétique** : Un bouton dédié permet de basculer entre votre ordre personnalisé et un tri par nom.
*   **Dark Mode Natif** : Basculez entre le thème "Code Matrix" (Vert/Noir) et un thème clair selon votre niveau d'accréditation.

### 🔍 Dossier de Détail (Detail)
*   **Multi-Photos** : Ne vous contentez pas d'une seule preuve. Ajoutez une galerie complète pour chaque individu.
*   **Zoom Tactile (Pinch-to-Zoom)** : Grâce à l'intégration de `PhotoView`, chaque détail des preuves photographiques peut être inspecté à la loupe.
*   **Censure Automatique** : Le système "redacte" (masque en noir) automatiquement les mots trop longs dans les descriptions pour simuler des documents confidentiels.

---

## 🛠️ Architecture Technique

L'application repose sur les piliers modernes du développement Android :

*   **Room Database** : Persistance des données. Vos cibles ne s'échappent pas, même après un redémarrage.
*   **ViewModel & Flow** : Gestion de l'état de l'UI pour une fluidité sans faille lors des rotations d'écran.
*   **ViewBinding** : Accès sécurisé et rapide aux composants graphiques.
*   **uCrop** : Bibliothèque de recadrage intégrée pour des photos de profil parfaites.

---

## 📸 Gestion Avancée des Médias

### 🔊 Immersion Sonore
Chaque interaction avec une preuve photographique déclenche un protocole sonore. 
*   **Sound of Murder** : 36 sons différents sont sélectionnés aléatoirement lors de la consultation des images pour une immersion totale.

### 🖼️ Protocole Photo
1. **Capture/Galerie** : Importation via l'appareil photo ou le stockage.
2. **Recadrage** : Passage obligatoire par l'algorithme de cropping.
3. **Plein Écran** : Un clic sur n'importe quelle photo l'ouvre dans un mode "Analyse" plein écran avec support du zoom.

---

## 🤫 Le Secret de JC (Easter Egg)

Le bouton **JC** n'est pas là par hasard. 
*   **Action** : Cliquez **7 fois rapidement** sur le bouton `JC` 🐤.
*   **Effet** : Déclenche le protocole secret `EasterEggDialog`. C'est notre hommage à lui, le seul moment où la Matrice montre sa vraie faille.

---

## 🎨 Design & Effets Visuels

| Effet | Description |
| :--- | :--- |
| **Animation Bounce** | Les images rebondissent lors de leur apparition pour confirmer le chargement. |
| **Matrix Font** | Utilisation de polices monospaces et de codes binaires pour l'esthétique terminal. |
| **Bords Lumineux** | Les photos sont encadrées par un halo vert (Matrix Green). |
| **Splash 2s** | Une animation de mise à l'échelle de 0.1x à 10x pour un impact visuel fort. |

---

## 🛠️ Installation pour les Développeurs

```kotlin
// Dépendances clés
implementation("com.github.yalantis:ucrop:2.2.8")      // Pour le crop
implementation("com.github.chrisbanes:PhotoView:2.3.0") // Pour le zoom
implementation("androidx.room:room-ktx:2.6.1")         // Pour la base de données
```

---

> **"Tu prends la pilule bleue, tout s'arrête. Tu prends la pilule rouge, tu restes au pays des merveilles et je t'emmène au tréfonds du terrier du lapin... avec JC."** 🐤💊 et merci... 

---
*Développé avec Mamour & passion un peu l'IA aussi, un peu pas beaucoup, a peine, léger, un soupçon, non merci, tout a la main "celles du voisin" - Dossiers Classifiés sous haute teneur en chocolat v7.0*🐤...

![Screenshot 1 Wanted7](screenshots/PicScreen1.png)
![Screenshot 2 Wanted7](screenshots/PicScreen2.png)	
![Screenshot 3 Wanted7](screenshots/PicScreen3.png)
![Screenshot 3 Wanted7](screenshots/PicScreen4.png)