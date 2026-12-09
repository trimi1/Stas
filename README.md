# STAS — Smart Thermometer & Alert System

Système distribué de simulation et de supervision de capteurs environnementaux (température et humidité relative), développé dans le cadre de l'UE *Programmation avancée* (B2 Informatique – HELMo).

Le dépôt contient deux applications synchronisées via une base de données **MySQL** :

- **[`stas.thermometer`](./stas.thermometer)** *(Java 17 / Gradle)* : Simulateur CLI d'un thermomètre intelligent par pièce (génération de mesures sur profil 24 h, détection d'alertes, persistance MySQL et exécution de commandes).
- **[`Stas.Monitor`](./Stas.Monitor)** *(C# 10 / .NET 6 / Avalonia UI)* : Application graphique permettant de superviser en temps réel l'ensemble des thermomètres et de modifier leurs sondes à distance.

---

## Architecture globale

```
+-----------------------+          +-------------------+          +-----------------------+
|   stas.thermometer    |  JDBC    |                   | ADO.NET  |     Stas.Monitor      |
|  (Instances CLI Java) | <------> |   Base de données | <------> |  (Interface GUI .NET) |
+-----------------------+          |       MySQL       |          +-----------------------+
                                   +-------------------+              
```

1. **Simulation & persistance** : Chaque instance `stas.thermometer` génère des mesures à partir d'un profil journalier, calcule des moyennes régulières et les enregistre en base de données via une transaction.
2. **Gestion des alertes** : Un écart anormal par rapport au profil déclenche une alerte persistée en base jusqu'au retour à la normale.
3. **Supervision & pilotage** : `Stas.Monitor` rafraîchit l'état des pièces depuis la base de données et permet d'envoyer des commandes d'ajustement aux thermomètres ciblés.

---

## Architecture logicielle

Les deux projets appliquent une séparation en couches inspirée de la **Clean Architecture** et du patron **MVP** (*Model-View-Presenter*) :

- **`Domains`** : Entités métier, règles d'agrégation/alertes et interfaces de repositories (aucune dépendance externe).
- **`Presentations`** : Présentateurs et contrats des vues (`*View`).
- **`Infrastructures`** : Parseur `.ini` et accès MySQL (`JDBC` / `ADO.NET`).
- **`Views`** : Interface utilisateur (console en Java, vues `.axaml` Avalonia en C#).
- **`App`** : Point d'entrée, injection des dépendances, arguments CLI et logs.


