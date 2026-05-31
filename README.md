# 📒 TP20 — Number Book

**Cours :** Programmation Mobile — Android avec Java  
**Technologie :** Android (Java) + PHP + MySQL + Retrofit

---

## 📱 Aperçu de l'application

![Number Book — Capture d'écran](./screenshot.png)

L'application **Number Book** lit les contacts du téléphone Android, les affiche dans un `RecyclerView`, les synchronise vers un backend PHP/MySQL distant via **Retrofit**, et permet une recherche distante par nom ou numéro.

---

## 🏗️ Architecture du projet

```
TP20-NumberBook/
│
├── numberbook-api/              ← Backend PHP (à déployer sur XAMPP/Laragon)
│   ├── config/
│   │   └── Database.php         connexion PDO MySQL
│   ├── model/
│   │   └── Contact.php          classe métier
│   ├── service/
│   │   └── ContactService.php   logique CRUD (insert / getAll / search)
│   └── api/
│       ├── insertContact.php    POST — insérer un contact
│       ├── getAllContacts.php   GET  — récupérer tous les contacts
│       └── searchContact.php   GET  — recherche par mot-clé
│
├── android-app/                 ← Projet Android Studio
│   └── app/src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/numberbook/
│       │   ├── model/
│       │   │   ├── Contact.java
│       │   │   └── ApiResponse.java
│       │   ├── network/
│       │   │   ├── ApiService.java        interface Retrofit
│       │   │   └── RetrofitClient.java    singleton Retrofit
│       │   ├── adapter/
│       │   │   └── ContactAdapter.java    RecyclerView adapter
│       │   └── MainActivity.java
│       └── res/layout/
│           ├── activity_main.xml
│           └── item_contact.xml
│
├── database.sql                 ← Script SQL (créer DB + table)
├── screenshot.html              ← Capture d'écran de l'app
└── README.md
```

---

## ⚙️ Mise en place

### 1. Base de données

Importer `database.sql` dans phpMyAdmin ou exécuter dans MySQL :

```sql
CREATE DATABASE IF NOT EXISTS numberbook CHARACTER SET utf8mb4;
USE numberbook;
CREATE TABLE contact (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    phone      VARCHAR(50)  NOT NULL,
    source     VARCHAR(50)  DEFAULT 'mobile',
    created_at DATETIME     DEFAULT CURRENT_TIMESTAMP
);
```

### 2. Backend PHP

Copier le dossier `numberbook-api/` dans `htdocs/` (XAMPP) ou `www/` (Laragon).

Vérifier dans `config/Database.php` :
```php
private $host     = "localhost";
private $dbName   = "numberbook";
private $username = "root";
private $password = "";
```

Tester dans le navigateur :
```
http://localhost/numberbook-api/api/getAllContacts.php
```

### 3. Application Android

1. Ouvrir `android-app/` dans **Android Studio**
2. Dans `RetrofitClient.java`, ajuster l'URL de base :
   - Émulateur : `http://10.0.2.2/numberbook-api/`
   - Appareil réel : `http://<IP_LAN>/numberbook-api/`
3. Lancer avec **Run ▶**

---

## 🔗 Dépendances Gradle

```groovy
implementation 'com.squareup.retrofit2:retrofit:2.11.0'
implementation 'com.squareup.retrofit2:converter-gson:2.11.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'com.google.android.material:material:1.11.0'
```

---

## 🔌 API REST

| Méthode | URL | Description |
|---------|-----|-------------|
| `POST` | `/api/insertContact.php` | Insérer un contact (JSON body) |
| `GET`  | `/api/getAllContacts.php` | Récupérer tous les contacts |
| `GET`  | `/api/searchContact.php?keyword=ali` | Recherche par nom ou numéro |

**Exemple de corps POST :**
```json
{ "name": "Amine Benyahia", "phone": "+212612345678" }
```

**Réponse :**
```json
{ "success": true, "message": "Contact inséré avec succès" }
```

---

## 🔐 Permissions Android

```xml
<uses-permission android:name="android.permission.READ_CONTACTS" />
<uses-permission android:name="android.permission.INTERNET" />
```

La permission `READ_CONTACTS` est demandée dynamiquement à l'exécution (API 23+).

---

## 🔄 Scénario de fonctionnement

1. Ouverture → demande de permission contacts
2. Lecture via `ContentResolver` → affichage dans `RecyclerView`
3. Clic **Synchroniser** → envoi vers le backend via Retrofit (POST)
4. Saisie dans la barre de recherche → requête `GET` vers `searchContact.php`
5. Résultats JSON → conversion GSON → mise à jour de la liste

---

