# TestAdriaBank – Architecture micro-services

Ce dépôt contient l’implémentation complète du TP « Évaluation Architecture Micro-services ». Il regroupe :

- Des micro-services Spring Boot (découverte, configuration, gateway, bénéficiaire, virement).
- Un frontend Angular (console web).
- Un client mobile Flutter.

## 1. Micro-services Spring Boot

### Structure

- `discovery-service` : serveur Eureka (`@EnableEurekaServer`) exposé sur `8761`.
- `config-service` : Spring Cloud Config Server (profil `native`) qui sert les fichiers `config-repo/`.
- `gateway-service` : Spring Cloud Gateway, routes `/beneficiaires/**` et `/virements/**`, CORS ouvert, fallback local sur `8888`.
- `beneficiaire-service` : CRUD Bénéficiaire (JPA + H2), validation Jakarta, semis de données et tests MockMvc.
- `virement-service` : gestion des virements (montant, description, date, type Normal/Instantané) avec filtres (bénéficiaire, type, plage de dates) et tests associées.

### Extraits

```java
// discovery-service/src/main/java/.../DiscoveryServiceApplication.java
@EnableEurekaServer
@SpringBootApplication
public class DiscoveryServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(DiscoveryServiceApplication.class, args);
  }
}
```

```yaml
# config-repo/gateway-service.yml
spring:
  cloud:
    gateway:
      discovery.locator.enabled: true
      routes:
        - id: beneficiaire-service
          uri: lb://beneficiaire-service
          predicates:
            - Path=/beneficiaires/**
        - id: virement-service
          uri: lb://virement-service
          predicates:
            - Path=/virements/**
      globalcors:
        corsConfigurations:
          '[/**]':
            allowedOrigins: "*"
            allowedMethods: [GET, POST, PUT, DELETE, OPTIONS]
            allowedHeaders: "*"
```

## 2. Frontend Angular (`frontend/`)

- Angular 17 + SCSS, thème pastel léger.
- Pages : tableau de bord, bénéficiaires, virements.
- Services `BeneficiaireService` et `VirementService` qui consomment la gateway (`http://localhost:8888` par défaut).
- Commandes : `npm install`, `npm start` (ou `npm run build` déjà vérifié).

## 3. Client mobile Flutter (`mobile_app/`)

- Projet créé avec `flutter create mobile_app`.
- Architecture : `AdriaBankApp` (Material 3) + `NavigationBar` à deux onglets :
  - `BeneficiairesScreen` : liste avec filtre (physique/morale), formulaire d’ajout.
  - `VirementsScreen` : liste filtrable (bénéficiaire, type, plage de dates), programmation d’un virement.
- `lib/services/api_client.dart` centralise les appels REST et détecte automatiquement l’URL par défaut :
  - `10.0.2.2:8888` pour l’émulateur Android.
  - `localhost:8888` pour web/desktop.
  - Personnalisation possible via `--dart-define=API_BASE_URL=http://<host>:8888`.
- Qualité : `flutter analyze` et `flutter test` passent.

Commande type :

```bash
cd mobile_app
../flutter/bin/flutter.bat run --dart-define=API_BASE_URL=http://192.168.1.10:8888
```

## Captures

- [images/1.png](images/1.png) – structure multi-modules.
- [images/2.png](images/2.png) – Eureka dashboard.
- [images/3-database-benificiare.png](images/3-database-benificiare.png) – H2 bénéficiaires.
- [images/4.png](images/4.png) – gateway dashboards.
- [images/5.png](images/5.png) – Angular bénéficiaires.
- [images/6.png](images/6.png) – Angular virements.

## Prochaines étapes

- Ajouter le chatbot demandé dans l’énoncé.
- Automatiser le déploiement (Docker/K8s) et ajouter des tests bout‑en‑bout.
