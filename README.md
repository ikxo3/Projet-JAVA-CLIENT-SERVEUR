# Projet DNO - DistinguishedNameObject

**Réalisé par** : Mohammed Imad Eddine KADRI & Yasser BAGHAZ

**Cours** : Modélisation et Programmation Orientée Objet  

**Date** : Décembre 2026

---

## 1. Présentation du Projet

Ce projet est une application **Client/Serveur** en Java. Elle permet à plusieurs utilisateurs d'échanger des objets (messages textuels ou fichiers) de manière sécurisée et anonyme via un réseau.

**Le principe fondamental :**
Le serveur centralisé **ne stocke jamais le contenu** des objets (le texte ou le fichier). Il stocke uniquement les métadonnées (le nom, le code anonymisé et le propriétaire).
Le contenu réel reste stocké chez le propriétaire (le client) et transite temporairement par le serveur uniquement lorsqu'un autre utilisateur le demande.

---

## 2. Architecture du Projet

Le code est organisé dans le package `dno` et comprend les fichiers suivants :

- **`Main.java`** : Point d'entrée de l'application. Permet de lancer le serveur ou un client.
- **`NetworkProtocol.java`** : Gère toute la communication réseau (Sockets, Threads, logique du Serveur et du Client).
- **`DistinguishedNameObjectFactory.java`** : Factory (Singleton) qui crée les objets DNO. Les classes `DN` et `DNO` sont cachées (private inner classes) pour respecter l'encapsulation.
- **`Encoder.java`** : Contient les algorithmes d'encodage (génération de codes à 6 chiffres).
- **`TransferableObject.java`** : Définit les types d'objets (`StringObject` pour le texte, `FileObject` pour les fichiers).
- **`DNOExceptions.java`** : Gère la hiérarchie des exceptions personnalisées.

---

## 3. Prérequis

- **Java JDK** (version 8 ou supérieure) installé.
- Un terminal (CMD, PowerShell ou le terminal intégré d'IntelliJ).

---

## 4. Compilation et Exécution

### Étape 1 : Compilation
Ouvrez un terminal, placez-vous à la racine du projet et exécutez :
```bash
# Créer le dossier de sortie
mkdir out

# Compiler tous les fichiers source
javac -encoding UTF-8 -d out src\dno\*.java
```

### Étape 2 : Lancer le Serveur
Dans un premier terminal, lancez le serveur :
```bash
java -cp out dno.Main server
```
*Vous verrez : `[SERVER] Ecoute sur le port 5555`. Laissez ce terminal ouvert.*

### Étape 3 : Lancer les Clients
Ouvrez **deux ou trois nouveaux terminaux** pour lancer les clients. Vous devez choisir l'algorithme d'encodage (`HASH` ou `REVERSE`).

```bash
# Exemple : Lancer le client Ali
java -cp out dno.Main client HASH

# Exemple : Lancer le client Pierre
java -cp out dno.Main client REVERSE
```

---

## 5. Scénario d'utilisation (Cas d'utilisation)

Voici comment Ali peut envoyer un message à Pierre :

1. **Ali** lance son client, tape `CONNECT` et entre son nom : `Ali`.
2. **Ali** tape `ADD`, entre un nom (`lieu`) et le contenu (`centreVille`).
3. **Ali** tape `LIST` pour envoyer sa liste au serveur.
4. **Ali** tape `DISPLAY` pour voir le code généré (ex: `937403`).
5. **Ali** envoie un message privé à Pierre (via `PRIVATE`) pour lui donner le code et son nom.
6. **Pierre** lance son client, tape `CONNECT` et entre son nom : `Pierre`.
7. **Pierre** tape `GET`, entre le code (`937403`) et le propriétaire (`Ali`).
8. **Le Serveur** vérifie que le code existe et que le propriétaire est bien Ali.
9. **Ali** reçoit automatiquement la demande `<REQUEST_OBJ>` et envoie le contenu.
10. **Pierre** reçoit le message : `<CLIENT> Received from Ali: centreVille`.

---

## 6. Liste des Commandes

| Commande | Description |
| :--- | :--- |
| `CONNECT` | Se connecter au serveur et enregistrer son nom. |
| `ADD` | Ajouter un message texte à sa liste locale. |
| `FILE` | Ajouter un fichier à sa liste locale. |
| `LIST` | Envoyer sa liste de métadonnées au serveur. |
| `DISPLAY` | Afficher la liste des objets enregistrés sur le serveur. |
| `GET` | Demander un objet à un autre utilisateur via son code. |
| `PRIVATE` | Envoyer un message privé à un autre utilisateur. |
| `DEL` | Supprimer un objet de sa liste et du serveur. |
| `QUIT` | Quitter l'application. |

---

## 7. Explication des Algorithmes d'Encodage

Le projet implémente deux algorithmes dans `Encoder.java` :

1. **`RandomNumericEncoder`** : Génère un code **aléatoire de 6 chiffres** (ex: `384370`).
2. **`RandomNumericEncoder2`** : Génère également un code **aléatoire de 6 chiffres** (variante).

**Note importante pour la soutenance :**
Ces algorithmes ne sont pas "bijectifs" (on ne peut pas retrouver le nom à partir du code). Cela respecte le principe d'**anonymisation** exigé : le serveur ne connaît que le code et le nom du propriétaire. Le contenu et le vrai nom restent stockés chez le client (le propriétaire), qui les retrouve grâce à sa liste locale.

---

## 8. Fonctionnalités Techniques

- **Encapsulation** : Les classes `DN` et `DNO` sont privées à l'intérieur de la Factory.
- **Héritage** : Les exceptions héritent de `DNOException`.
- **Interfaces** : `Encoder` et `TransferableObject` sont des interfaces.
- **Threads** : Le client possède un thread d'écoute (`listener`) qui tourne en permanence pour recevoir les messages du serveur sans bloquer l'utilisateur.
- **Lambda Expressions** : Utilisées dans `CommandRegistry` pour simplifier la gestion des commandes.
- **Exceptions** : Toutes les erreurs métier sont gérées via `DNOExceptions`.
