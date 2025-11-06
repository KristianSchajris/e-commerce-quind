# Despliegue en Kubernetes (Minikube/Kind)

## Requisitos
- `kubectl` y `minikube` (o `kind`).
- Docker instalado.

## Construir imágenes locales

```bash
# En la raíz del repo
docker build -t ecommerce/api-gateway:1.0.0 -f api-gateway/Dockerfile .
docker build -t ecommerce/order-service:1.0.0 -f order-service/Dockerfile .
docker build -t ecommerce/payment-service:1.0.0 -f payment-service/Dockerfile .
docker build -t ecommerce/notification-service:1.0.0 -f notification-service/Dockerfile .
```

### Cargar imágenes al cluster

- Minikube:
```bash
minikube start
minikube image load ecommerce/api-gateway:1.0.0 \
  ecommerce/order-service:1.0.0 \
  ecommerce/payment-service:1.0.0 \
  ecommerce/notification-service:1.0.0
```

- Kind:
```bash
kind create cluster
kind load docker-image ecommerce/api-gateway:1.0.0
kind load docker-image ecommerce/order-service:1.0.0
kind load docker-image ecommerce/payment-service:1.0.0
kind load docker-image ecommerce/notification-service:1.0.0
```

## Desplegar manifiestos

```bash
kubectl apply -k k8s/base
kubectl -n ecommerce get pods,svc
```

Servicios expuestos:
- `api-gateway` NodePort `30080`

Obtener URL en Minikube:
```bash
minikube service -n ecommerce api-gateway --url
```

## Configuración y variables
Los deployments ya están configurados con variables equivalentes a `docker-compose.yml`:
- Postgres por servicio: `order-db`, `payment-db`, `notification-db`
- Mongo event store por servicio: `order-events-db`, `payment-events-db`, `notification-events-db`
- Redis: `redis`
- Kafka/Zookeeper: `kafka`, `zookeeper`

## Observabilidad y salud
- Endpoints Actuator: `/actuator/health`, `/actuator/metrics` en cada servicio
- API Gateway health: `/health`

## Notas
- Este setup es para desarrollo: una réplica por servicio y un broker Kafka.
- Para producción: usar operadores (Strimzi para Kafka), PVCs con StorageClass, HPA, Ingress con TLS, Secrets para credenciales.