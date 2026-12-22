# TP — Migration Eureka vers Consul et Docker Compose

Projet adapté du dépôt public indiqué dans le sujet : https://github.com/lachgar/ms_rest_template, branche main, instantané 177c56bc6f0f3e8b5ecaf7be876a2bc38e7c739c.
Les modules, classes métier et endpoints d'origine sont conservés, avec des corrections de configuration et des données de démonstration. Java 17, Spring Boot 3.5.0, Spring Cloud 2025.0.0. Java 11 n'est pas suffisant pour Spring Boot 3.

## Organisation

- `avant-eureka/` : version de référence avec quatre modules Maven (server_eureka, client, car, gateway).
- `client/`, `car/`, `gateway/` : version Consul ; le serveur Eureka n'est plus nécessaire.
- `Dockerfile` : construction multi-stage commune, paramétrée par module.
- `docker-compose.yml` : Consul, MySQL, Client, Voiture, Gateway.
- `docker/init.sql` : création des deux bases MySQL.
- `tests/smoke.py` : tests HTTP de la migration, à exécuter après lancement.
- `captures/` : captures d'écran réellement obtenues lors de la validation.
- `resultats/` : données et traces effectivement collectées.

## Architecture

```text
Navigateur / Postman
       |
       v    http://localhost:8888
SERVICE-GATEWAY
       |  résolution des services via Consul (8500)
       +---------------------+
       v                     v
SERVICE-CLIENT          SERVICE-VOITURE
     8088                    8082
       |                     |  RestTemplate @LoadBalanced
       |                     +--> http://SERVICE-CLIENT/api/client
       v                     v
Micro_ClientDB          Micro_VoitureDB
        MySQL : localhost:3309 (3306 dans Docker)
```

## 1. État initial Eureka (optionnel)

Démarrer MySQL local sur 3309 ou adapter `DB_URL` et `DB_PASSWORD` dans les deux services. Les scripts créent les tables et insèrent trois clients et trois voitures sur une base vide.
Depuis le dossier `avant-eureka` :

```bash
mvn clean package
```
Puis, dans quatre terminaux, lancer successivement :
```bash
java -jar server_eureka/target/server_eureka-1.0.0.jar
java -jar client/target/client-1.0.0.jar
java -jar car/target/car-1.0.0.jar
java -jar gateway/target/gateway-1.0.0.jar
```

Vérifier http://localhost:8761 : SERVICE-CLIENT, SERVICE-VOITURE et SERVICE-GATEWAY doivent apparaître. Vérifier http://localhost:8888/SERVICE-VOITURE/api/car/1.
Arrêter les quatre applications avec Ctrl+C avant de passer à la version Consul.

## 2. Changements effectués

1. Supprimer spring-cloud-starter-netflix-eureka-client, remplacer par spring-cloud-starter-consul-discovery.
2. Supprimer les propriétés `eureka` et conserver `@EnableDiscoveryClient`.
3. Configurer `spring.cloud.consul.host` / `port` ainsi que `discovery.service-name` (objet YAML, pas chaîne directement sous discovery).
4. Activer Spring Boot Actuator et le check HTTP `/actuator/health`. L'adresse de chaque instance est localhost en mode natif, et le nom DNS de son conteneur avec Compose.
5. La Gateway fabrique automatiquement des routes `lb://SERVICE-CLIENT` et `lb://SERVICE-VOITURE`. Le service Voiture utilise directement `http://SERVICE-CLIENT/api/client` avec RestTemplate et LoadBalancer.
6. Le nom SERVICE-CAR du dépôt original est normalisé en SERVICE-VOITURE ; le port Client passe de 8081 à 8088 comme dans le sujet.
7. Correction du champ mal orthographié `matricue` dans la réponse en `matricule`, de l'âge du DTO (Float), et de l'initialisation des données (identifiants générés JPA).

## 3. Démarrage local Consul

Télécharger Consul depuis https://developer.hashicorp.com/consul/install.
Avec MySQL local démarré sur 3309, lancer dans un terminal :

```bash
consul agent -dev -ui
```

Compiler depuis la racine de ce ZIP (pas le sous-dossier avant-eureka) :
```bash
mvn clean package
```

Dans trois terminaux :
```bash
java -jar client/target/client-1.0.0.jar
java -jar car/target/car-1.0.0.jar
java -jar gateway/target/gateway-1.0.0.jar
```

Consul : http://localhost:8500/ui/dc1/services

En cas de MySQL local sur 3306, modifier l'URL dans les deux fichiers application.yml (ou définir DB_URL pour chaque service). Adapter DB_USER / DB_PASSWORD en fonction de votre installation. Sous Windows PowerShell : `$env:DB_PASSWORD = "votre_mot_de_passe"`.

## 4. Démarrage Docker Compose

Arrêter les applications et bases natives qui utilisent les mêmes ports ; démarrer Docker Desktop.
Depuis la racine du projet :

```bash
docker compose config
docker compose up --build -d
docker compose ps
docker compose logs -f client car gateway consul
```

Consul et MySQL sont lancés automatiquement. Les dépendances de démarrage attendent leurs checks de santé. Le mot de passe de démonstration MySQL est `tp-local`, modifiable par le fichier .env (copier .env.example). Attention : le changement de mot de passe ne modifie pas celui d'un volume MySQL déjà initialisé. Les ports sont liés à localhost, et les services communiquent sur le réseau interne Docker. Les URI Consul enregistrent les noms DNS des conteneurs, jamais localhost.

Pour arrêter sans effacer les données MySQL :
```bash
docker compose down
```
<img width="250" height="279" alt="image" src="https://github.com/user-attachments/assets/8225c317-c882-414c-a5c9-fc222cc087e8" />
<img width="176" height="80" alt="image" src="https://github.com/user-attachments/assets/73285947-48c0-4866-b1ab-8e2450d65335" />
<img width="166" height="88" alt="image" src="https://github.com/user-attachments/assets/51a7e310-8e82-495e-8ddd-2d9bb45878d3" />


