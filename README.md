# tasks-api

API REST de gestion de tâches (Java 21, Spring Boot), avec Docker, Kubernetes, CI/CD, observabilité et scans de sécurité. Les tâches sont gardées en mémoire : elles sont perdues au redémarrage.

## Prérequis

- JDK 21
- Docker et Docker Compose
- kind et kubectl (pour Kubernetes)

Les commandes ci-dessous sont écrites pour bash (Git Bash sous Windows).

## Lancer en local

```bash
./mvnw verify            # compile et teste
./mvnw spring-boot:run   # démarre sur http://localhost:8080
```

Sans Jaeger démarré, l’envoi des traces échoue, mais l’API fonctionne.

## Image Docker publiée

Image sur Docker Hub : [chadha111/tasks-api](https://hub.docker.com/r/chadha111/tasks-api)

```bash
docker run --rm -p 8080:8080 chadha111/tasks-api:latest
```

## Docker Compose

```bash
docker compose up --build
```

| Service | Adresse |
|---|---|
| API | http://localhost:8080/tasks |
| Métriques | http://localhost:8080/actuator/prometheus |
| Jaeger (traces) | http://localhost:16686 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin / admin) |

Dans Grafana : ajouter une source de données Prometheus avec l’URL `http://prometheus:9090`, puis importer `grafana-dashboard.json`.

Logs JSON : `docker compose logs app`.

## Exemples d’API

```bash
curl -i -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" -d '{"title":"demo"}'   # 201
curl -i http://localhost:8080/tasks                            # 200, liste
curl -i http://localhost:8080/tasks/1                          # 200 ou 404
curl -i -X DELETE http://localhost:8080/tasks/1                # 204
```

Un titre vide renvoie une erreur 400. La description OpenAPI est dans `openapi.yaml`.

## Kubernetes (kind)

Arrêter d’abord Docker Compose (`docker compose down`) pour libérer le port 8080.

```bash
kind create cluster
docker build -t tasks-api:ci .
kind load docker-image tasks-api:ci
kubectl apply -f k8s/
kubectl rollout status deployment/tasks-api
kubectl port-forward svc/tasks-api 8080:80
```

Traces, dans un second terminal : `kubectl port-forward svc/jaeger 16686:16686`.

## CI/CD

Le workflow `.github/workflows/ci.yml` compile, teste, lance Semgrep (SAST), construit l’image, la déploie dans un cluster kind, puis lance OWASP ZAP (DAST). Les rapports sont dans l’artefact `security-reports`. Sur `main`, l’image est publiée sur Docker Hub.

Secrets nécessaires : `DOCKERHUB_USERNAME` et `DOCKERHUB_TOKEN`.

## Preuves

- [Captures d’observabilité et de Kubernetes](docs/captures)
- [Rapports de sécurité avant et après correction](docs/security)