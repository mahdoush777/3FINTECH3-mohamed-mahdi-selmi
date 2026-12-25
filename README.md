# DevOps-AppGestionDesProjets

Ce dépôt contient un projet **Spring Boot** (backend) et **Angular** (frontend) utilisé dans le cadre du module **DevOps**.  
Il sert de support pratique pour mettre en œuvre un pipeline Jenkins basé sur l'intégration continue (CI) et la livraison continue (CD).

L'objectif principal est de permettre aux étudiants de :
- Configurer un pipeline **SCM** (Source Code Management) avec Jenkins
- Automatiser le **build** du projet (Maven + npm)
- Exécuter des **tests unitaires** (si disponibles)
- Générer un **livrable** déployable

---

## 📁 Structure du projet

```
DevOps-AppGestionDesProjets/
├── backend/          # API REST Spring Boot (Java 17, Maven)
│   ├── src/
│   │   └── main/java/tn/esprit/backend/
│   │       ├── entity/
│   │       ��── repository/
│   │       ├── service/
│   │       └── controller/
│   └── pom.xml
├── frontend/         # Application Angular 22 (Node.js, npm)
│   ├── src/
│   │   └── app/
│   │       ��── models/
│   │       ├── services/
│   │       ├── components/
│   │       └── pages/
│   └── package.json
└── README.md
```

---

## 🧩 Modèle de données

Le projet simule une application de gestion de projets pour une organisation composée d'entreprises, d'équipes et de projets.

| Entité | Description |
|---|---|
| `Entreprise` | Possède un nom et une adresse, regroupe plusieurs équipes |
| `Equipe` | Appartient à une entreprise, a un nom et une spécialité, travaille sur plusieurs projets |
| `Projet` | Sujet de travail partagé entre plusieurs équipes |
| `ProjetDetaille` | Détails techniques d'un projet : technologie, coût provisoire, date de début |

---

## ⚙️ Prérequis

Avant de lancer le projet, vérifier que les outils suivants sont installés :

| Outil | Version minimale | Vérification |
|---|---|---|
| Java JDK | 17 | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| Node.js | 18+ | `node -v` |
| npm | 9+ | `npm -v` |
| Angular CLI | 22+ | `ng version` |
| MySQL | 8.0+ | `mysql --version` |

---

## 🗄️ Configuration de la base de données

Le backend se connecte à une base de données **MySQL**.  
Les paramètres de connexion se trouvent dans `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/test_db?createDatabaseIfNotExist=true}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
```

> La base de données `test_db` est créée automatiquement au premier démarrage.  
> Le mot de passe n'est jamais écrit dans le code : le donner avec la variable d'environnement
> `SPRING_DATASOURCE_PASSWORD` avant de lancer le backend.

Les tests (`mvn test`) utilisent une base H2 en mémoire : ils fonctionnent sans MySQL.

---

## 🚀 Lancer le projet

### 1. Backend — Spring Boot

```bash
cd backend

# Compiler et lancer
mvn spring-boot:run
```

Le backend démarre sur **http://localhost:8080**

Pour vérifier : ouvrir `http://localhost:8080/entreprise/all` → doit retourner `[]`

### 2. Frontend — Angular

> Ouvrir un **second terminal** sans fermer celui du backend.

```bash
cd frontend

# Installer les dépendances (première fois uniquement)
npm install

# Lancer le serveur de développement
ng serve -o
```

L'application s'ouvre automatiquement sur **http://localhost:4200**

En développement, `ng serve` transmet les appels `/api` au backend (`frontend/src/proxy.conf.json`).

### 3. Ou tout lancer avec Docker

```bash
cp .env.example .env              # puis choisir les mots de passe dans .env
(cd backend && mvn package)       # fabrique le .jar
docker compose up -d --build
```

| Adresse | Contenu |
|---|---|
| `http://localhost:4200` | Angular, servi par Nginx |
| `http://localhost:4200/api/entreprise/all` | L'API, à travers Nginx |
| `http://localhost:8082/entreprise/all` | L'API, directement |

### 4. Ou sur Kubernetes

Dans la machine virtuelle, une fois Minikube installé (`vagrant/kubernetes.sh`) :

```bash
bash ~/projet/k8s/deployer.sh
kubectl get pods,services,endpointslices
```

| Fichier | Contenu |
|---|---|
| `k8s/mysql.yaml` | MySQL : volume pour les données, Service interne |
| `k8s/backend.yaml` | Spring Boot : attend MySQL, Service ouvert sur le port 30082 |
| `k8s/frontend.yaml` | Angular et Nginx : Service ouvert sur le port 30080 |
| `k8s/deployer.sh` | Crée les mots de passe au hasard, puis lance les trois composants |

L'application répond sur `http://192.168.33.10:30080` et l'API sur `http://192.168.33.10:30080/api/entreprise/all`.

---

## 🔌 Endpoints REST disponibles

### Entreprise — `/entreprise`
| Méthode | URL | Description |
|---|---|---|
| GET | `/entreprise/all` | Lister toutes les entreprises |
| GET | `/entreprise/get/{id}` | Obtenir une entreprise par ID |
| POST | `/entreprise/add` | Ajouter une entreprise |
| PUT | `/entreprise/update` | Modifier une entreprise |
| DELETE | `/entreprise/delete/{id}` | Supprimer une entreprise |

### Equipe — `/equipe`
| Méthode | URL | Description |
|---|---|---|
| GET | `/equipe/all` | Lister toutes les équipes |
| GET | `/equipe/get/{id}` | Obtenir une équipe par ID |
| POST | `/equipe/add` | Ajouter une équipe |
| PUT | `/equipe/update` | Modifier une équipe |
| DELETE | `/equipe/delete/{id}` | Supprimer une équipe |
| PUT | `/equipe/assign-entreprise/{equipeId}/{entrepriseId}` | Affecter une équipe à une entreprise |
| PUT | `/equipe/assign-projet/{equipeId}/{projetId}` | Affecter une équipe à un projet |

### Projet — `/projet`
| Méthode | URL | Description |
|---|---|---|
| GET | `/projet/all` | Lister tous les projets |
| GET | `/projet/get/{id}` | Obtenir un projet par ID |
| POST | `/projet/add` | Ajouter un projet |
| PUT | `/projet/update` | Modifier un projet |
| DELETE | `/projet/delete/{id}` | Supprimer un projet |

### Projet Détaillé — `/projet-detaille`
| Méthode | URL | Description |
|---|---|---|
| GET | `/projet-detaille/all` | Lister tous les projets détaillés |
| GET | `/projet-detaille/get/{id}` | Obtenir un projet d��taillé par ID |
| POST | `/projet-detaille/add` | Ajouter un projet détaillé |
| PUT | `/projet-detaille/update` | Modifier un projet détaillé |
| DELETE | `/projet-detaille/delete/{id}` | Supprimer un projet détaillé |
| PUT | `/projet-detaille/assign-projet/{pdId}/{projetId}` | Affecter à un projet |

---

## 🔧 Pipeline Jenkins (CI/CD)

Le fichier `Jenkinsfile` décrit le pipeline. Jenkins regarde GitHub toutes les 2 minutes et le lance dès qu'un commit arrive.

| Étape | Commande | Rôle |
|---|---|---|
| 1. Récupérer le code | `checkout scm` | Prend la dernière version sur GitHub |
| 2. Compiler | `mvn clean compile` | Repère les erreurs de code |
| 3. Tester | `mvn test` | Lance les tests Spring et mesure la couverture |
| 4. SonarQube et Quality Gate | `mvn sonar:sonar` | Bloque si la qualité est mauvaise |
| 5. Créer le livrable | `mvn package` | Fabrique le `.jar` |
| 6. Tester et construire Angular | `docker build --target construction` | Lance les tests Angular et construit le site |
| 7. Construire et publier les images | `docker build`, `docker push` | Envoie les deux images sur Docker Hub |
| 8. Déployer sur Kubernetes | `bash k8s/deployer.sh <version>` | Remplace les pods sans coupure |
| 9. Vérifier l'application | `curl` | Teste Nginx, Spring et MySQL ensemble |

---

## 📈 Supervision

```bash
docker compose -f monitoring/docker-compose.yml up -d --build
```

| Adresse | Contenu |
|---|---|
| `http://192.168.33.10:3000` | Grafana : tableau de bord de l'application et du pipeline |
| `http://192.168.33.10:9090` | Prometheus : mesures et alertes |

Spring publie ses mesures sur `/actuator/prometheus`, et son état sur `/actuator/health` (lu par Kubernetes).

---

## 🛠️ Stack technique

| Couche | Technologie |
|---|---|
| Backend | Spring Boot 4.1.0, Spring Data JPA, Spring Web MVC |
| Base de données | MySQL 8.0 |
| ORM | Hibernate |
| Utilitaires | Lombok |
| Frontend | Angular 22 (Standalone Components) |
| HTTP Client | Angular HttpClient |
| Build backend | Apache Maven |
| Build frontend | npm / Angular CLI |
| CI/CD | Jenkins |
| Conteneurisation | Docker, Nginx pour Angular |
| Orchestration | Kubernetes (Minikube) |
| Qualité du code | SonarQube |
| Supervision | Prometheus, Grafana |

---

## 👤 Auteur

**ESPRIT — UP ASI**  