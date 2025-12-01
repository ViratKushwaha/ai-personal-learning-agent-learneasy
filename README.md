# AI Personal Learning Agent

A Spring Boot + Angular application using Google ADK for personal learning agents.

## Prerequisites

*   Java 21
*   Docker
*   Kubernetes (Minikube or Docker Desktop K8s)
*   Maven

## Build & Run

### 1. Build the Application

```bash
mvn clean package -DskipTests
```

### 2. Build Docker Image

```bash
docker build -t ai-personal-learning-agent:latest .
```

### 3. Deploy Infrastructure (Postgres & Milvus)

```bash
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/milvus.yaml
```

Wait for the pods to be ready:

```bash
kubectl get pods
```

### 4. Deploy Application

Ensure you have your Google API Key secret created:

```bash
kubectl create secret generic agent-secrets --from-literal=google-api-key=YOUR_API_KEY
```

Then deploy the app:

```bash
kubectl apply -f k8s/app.yaml
```

### 5. Access Application

The application service is exposed as a LoadBalancer.

```bash
kubectl get svc agent-app
```

Access via `http://localhost:80` (or the external IP provided by K8s).
