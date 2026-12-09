# Stas.Monitor
Application de supervision graphique du système **STAS**, développée en **C# 10 / .NET 6** avec **Avalonia UI 11**. Elle centralise l'état des thermomètres connectés à la base de données **MySQL** et permet d'agir à distance sur leurs sondes.

## Fonctionnalités
- **Vue globale en temps réel** : Affichage par pièce des dernières valeurs (température, humidité) et des alertes en cours (début, durée, mise à jour/fin).
- **Historique et filtres** : Consultation des séries temporelles avec filtrage par type de sonde et par fenêtre de temps (`30 s`, `1 min`, `5 min`).
- **Contrôle à distance** : Boutons d'incrémentation et de décrémentation envoyant des commandes en base de données aux instances `stas.thermometer`.

## Structure de la solution

(Les mesures et alertes sont enregistré dans des fichiers CSV.)
<img width="1463" height="746" alt="image" src="https://github.com/user-attachments/assets/bd2c70dc-df93-4024-9123-09c85c5af107" />
<img width="1487" height="498" alt="image" src="https://github.com/user-attachments/assets/73849271-7051-4993-a054-ddd93922b828" />

```

Stas.Monitor/
├── Stas.Monitor.Domains/             # Modèles métier et interfaces
├── Stas.Monitor.Presentations/       # Présentateurs (MVP) et interfaces des vues
├── Stas.Monitor.Infrastructures/     # Parseur INI et accès MySQL (ADO.NET)
├── Stas.Monitor.Views/               # Vues Avalonia (.axaml)
├── Stas.Monitor.App/                 # Point d'entrée, DI, CLI (CommandLineParser) et logs (Serilog)
└── *.Tests/                          # Tests unitaires (NUnit, NSubstitute) et d'architecture (NetArchTest)

```

## Prérequis et lancement
- **.NET 6.0 SDK** (ou supérieur compatible)
- Serveur **MySQL** accessible avec la base STAS
- Fichier `.ini` configurant l'accès BDD et les thermomètres à superviser

```bash
# Cloner et exécuter les tests
git clone [https://github.com/trimi1/Stas.git](https://github.com/trimi1/Stas.git)
cd Stas/Stas.Monitor
dotnet test

# Lancer l'application
dotnet run --project Stas.Monitor.App -- --config-file <chemin/vers/config.ini>

```

### Exemple de configuration (`.ini`)

```ini
[ConnexionDATA] (NOTE : Mes identifiants de connexion ne sont évidemment plus fonctionnels.)
Server=192.168.132.200
Port=13306
User=E200231
Password=0231
[names]
thermometre1 = Living Room 1
thermometre2 = Salon
thermometre3 = Salle à manger
[paths]
mesures = CSVfile\mesures.csv
alertes = CSVfile\alertes.csv
