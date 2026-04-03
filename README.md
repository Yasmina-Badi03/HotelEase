# HotelEase

HotelEase est une application mobile dédiée à la réservation et à la gestion d’hôtels, conçue pour offrir une expérience fluide et intuitive aux utilisateurs. Elle s’appuie sur une architecture moderne côté mobile basée sur **MVVM**, **Jetpack Compose** et **Retrofit**, ainsi qu’un backend robuste développé avec **Node.js**, **Express.js** et **MongoDB**.

Dans un contexte de digitalisation croissante du secteur hôtelier, HotelEase se positionne comme une solution complète permettant de connecter les différents acteurs de l’écosystème hôtelier. L’application répond aux besoins essentiels des voyageurs tels que la recherche personnalisée d’hôtels, la gestion centralisée des réservations et l’interaction via des avis. Elle propose également un système d’authentification sécurisé permettant de différencier les rôles entre clients, hôteliers et administrateurs, afin de garantir une gestion efficace de la plateforme.

Grâce à cette architecture moderne et évolutive, HotelEase permet d’offrir une expérience utilisateur performante tout en facilitant la gestion des établissements et des réservations.

---

# Technologies utilisées

### Mobile (Frontend)

* Kotlin
* Jetpack Compose
* MVVM Architecture
* Retrofit
* Android Studio

### Backend

* Node.js
* Express.js
* MongoDB
* JWT Authentication

### Stockage des images

* Cloudinary

---

# Gestion des images avec Cloudinary

Pour gérer efficacement les images des hôtels (photos des chambres, hôtels, etc.), le projet utilise **Cloudinary**, un service cloud spécialisé dans le stockage et la gestion d’images.

Au lieu de stocker directement les images dans le serveur ou dans la base de données, les images sont envoyées vers Cloudinary. Ce service :

* stocke les images dans le cloud
* génère une URL sécurisée pour chaque image
* optimise automatiquement les images
* améliore les performances de l’application

Dans la base de données MongoDB, seule l’**URL de l’image** retournée par Cloudinary est enregistrée. Cette approche est considérée comme une **bonne pratique** car elle évite de surcharger le serveur et facilite la gestion des fichiers multimédias.

---

# Configuration du projet

## 1. Cloner le projet

```bash
git clone <repository_url>
```

---

## 2. Configuration des variables d'environnement

Copier le fichier d'exemple :

```bash
cp .env.example .env
```

Puis remplir les variables avec vos propres valeurs :

```env
PORT=5000
MONGODB_URI=mongodb://localhost:27017/HotelEase
JWT_SECRET=your_jwt_secret

CLOUD_NAME=your_cloud_name
CLOUD_API_KEY=your_cloud_api_key
CLOUD_API_SECRET=your_cloud_api_secret
```

---

## 3. Installer les dépendances

```bash
npm install
```

---

## 4. Installer Cloudinary

Le backend utilise le package officiel Cloudinary pour gérer l'upload et la gestion des images.

```bash
npm install cloudinary multer
```

---

## 5. Lancer le serveur

```bash
npm start
```

Le serveur backend sera accessible sur :

```
http://localhost:5000
```


---

# Fonctionnalités principales

* Recherche d'hôtels
* Consultation des détails des hôtels
* Réservation de chambres
* Gestion des réservations
* Ajout et consultation des avis
* Authentification sécurisée (JWT)
* Gestion des images avec Cloudinary

---
