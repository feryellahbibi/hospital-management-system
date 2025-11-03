# Système de Gestion Hospitalière

Application Spring Boot pour la gestion des patients, des médecins, des rendez-vous et des dossiers médicaux.

## Fonctionnalités

- Gestion des patients
- Gestion des médecins
- Prise de rendez-vous
- Gestion des dossiers médicaux
- Interface de base de données H2

## Prérequis

- Java 17 ou supérieur
- Maven 3.6.3 ou supérieur

## Installation

1. Cloner le dépôt :
   ```bash
   git clone [URL_DU_DEPOT]
   cd demo
   ```

2. Compiler le projet :
   ```bash
   mvn clean install
   ```

## Lancement

```bash
mvn spring-boot:run
```

## Accès à l'application

- **Application** : [http://localhost:9090](http://localhost:9090)
- **Console H2** : [http://localhost:9090/h2-console](http://localhost:9090/h2-console)
- **API Patients** : [http://localhost:9090/api/patients](http://localhost:9090/api/patients)

### Configuration de la console H2

- **JDBC URL** : `jdbc:h2:mem:testdb`
- **User Name** : `sa`
- **Password** : (laissez vide)

## Structure du projet

- `src/main/java/com/example/demo/entity/` : Entités JPA
- `src/main/java/com/example/demo/repository/` : Interfaces de repository
- `src/main/java/com/example/demo/service/` : Couche de service
- `src/main/java/com/example/demo/controller/` : Contrôleurs REST
- `src/main/resources/application.properties` : Configuration de l'application

## Données de test

L'application est préchargée avec des données de test au démarrage.

## Auteur

[Votre nom]

## Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.
