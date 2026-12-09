# stas.thermometer

Simulateur de thermomètre intelligent en ligne de commande (CLI) du système **STAS**, développé en **Java 17** avec **Gradle 8.3**. Chaque instance simule les sondes de température et d'humidité d'une pièce à partir d'un fichier `.ini`.

---

## Fonctionnalités

- **Simulation sur profil 24 h** : Interpolation linéaire des valeurs attendues à partir des jalons du fichier `.ini` avec variation aléatoire.
- **Agrégation et alertes** : Calcul de moyennes régulières, détection des dépassements de seuil (`Surchauffe`, `Refroidissement`, `Trop Humide`, `Trop Sec`) et persistance transactionnelle en base **MySQL** via **JDBC**.
- **Contrôle local et distant** : Ajustement manuel des sondes via la console (sélection de sonde, hausse/baisse) et exécution automatique des commandes envoyées en base par `Stas.Monitor`.

---

## Structure du projet
<img width="1353" height="729" alt="image" src="https://github.com/user-attachments/assets/bd2f7b22-577f-4af8-9a1a-66ab98340528" />
(Les mesures et alertes sont enregistré dans des fichiers CSV.)

<img width="1487" height="498" alt="image" src="https://github.com/user-attachments/assets/73849271-7051-4993-a054-ddd93922b828" />

```

stas.thermometer/
├── Domains/            # Logique métier (sondes, profils, alertes) et interfaces
├── Presentations/      # Présentateurs et contrats d'affichage
├── Infrastructures/    # Parseur INI et persistance MySQL (JDBC)
├── Views/              # Affichage et commandes en ligne de commande
└── App/                # Point d'entrée, minuterie multi-thread, CLI (jopt-simple) et logs (log4j)

```

---

## Prérequis et lancement

- **JDK 17** et **Gradle 8.3** (ou wrapper `./gradlew` inclus)
- Serveur **MySQL** accessible avec le schéma STAS
- Un fichier `.ini` par pièce simulée (plusieurs instances peuvent tourner en parallèle)

```bash
# Cloner et compiler
git clone [https://github.com/trimi1/Stas.git](https://github.com/trimi1/Stas.git)
cd Stas/stas.thermometer
./gradlew build

# Lancer une instance (Linux / macOS)
./gradlew run --args="--config-file <chemin/vers/salon.ini>"

# Lancer une instance (Windows)
gradlew.bat run --args="--config-file <chemin\vers\salon.ini>"

```

### Exemple de configuration (`.ini`)

```ini
[general]
name=Salon 1

[format]
temperature=00.00°
humidity=0%
datetime=dd/MM/yyyy à HH:mm:ss

[profile]
j00=18
j01=19
j02=20
j03=19

[humidity]
j00=50
j01=55
j02=50
j03=45

[database]
url=jdbc:mysql://localhost:3306/stas
user=utilisateur
password=motdepasse
