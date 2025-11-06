# E‑Commerce Quind

Monorepo de microservicios para un e‑commerce, construido con Spring Boot y enfoque reactivo donde aplica. El proyecto incluye `api-gateway`, `order-service`, `payment-service`, `notification-service`, mensajería con Kafka/Zookeeper, caché con Redis y persistencia en PostgreSQL y MongoDB. Se ejecuta en desarrollo con Docker Compose y puede desplegarse en Kubernetes mediante Kustomize.

Repositorio en GitHub: https://github.com/KristianSchajris/e-commerce-quind.git

## Arquitectura
- `api-gateway`: Puerta de entrada basada en Spring Cloud Gateway. Expone `/actuator/health` y enruta a los servicios internos.
- `order-service`: Gestión de órdenes. Usa PostgreSQL (R2DBC) y MongoDB para eventos.
- `payment-service`: Procesamiento de pagos con Spring WebFlux donde aplica. Usa PostgreSQL (R2DBC) y MongoDB para eventos.
- `notification-service`: Envío de notificaciones. Usa PostgreSQL (R2DBC), MongoDB y Redis.
- `redis`: Caché y soporte para rate limiting y health checks.
- `kafka` y `zookeeper`: Event streaming para integración entre servicios.
- Bases de datos: `*-db` (PostgreSQL) y `*-events-db` (MongoDB) por servicio.

Diagrama C4 y material adicional en `docs/architecture/*`.

## Requisitos
- `Docker` y `Docker Compose` (v2)
- `kubectl` y `kustomize` para Kubernetes
- `Java 21` y `Maven 3.9.x` (opcional, para build local)
- Terminal bash/zsh (opcional `make`)

## Estructura del repositorio
- `api-gateway/`, `order-service/`, `payment-service/`, `notification-service/`: código de servicios y `Dockerfile` correspondiente.
- `k8s/base/`: manifiestos de Kubernetes (Namespace, Services, Deployments, StatefulSets) con `kustomization.yaml`.
- `docker-compose.yml`: orquestación local de todos los servicios.
- `docs/`: documentación de arquitectura, APIs y guías de operación.
- `scripts/`: utilidades para pruebas (`run_all_tests.py`, `integration_test.py`, `performance_test.py`).

## Configuración
- Variables por defecto en `.env.example`; copia a `.env` para personalizar.
- Principales variables de entorno en `docker-compose.yml`:
  - `GATEWAY_PORT`, `ORDER_SERVICE_PORT`, `PAYMENT_SERVICE_PORT`, `NOTIFICATION_SERVICE_PORT`
  - `REDIS_HOST`, `REDIS_PORT`, `REDIS_DATABASE`, `REDIS_PASSWORD`
  - `KAFKA_BOOTSTRAP_SERVERS`
  - Conexiones de BD por servicio (`R2DBC_URL`, `R2DBC_USERNAME`, `R2DBC_PASSWORD`)

## Paso a paso: Docker Compose
1) Preparar entorno
   - Clonar repo y situarte en la raíz: `cd e-commerce-quind`
   - Copiar variables: `cp .env.example .env` (opcional, ajusta si deseas cambios)

2) Compilar artefactos Java (sin tests para rapidez)
   - Opcional por módulo:
     - `mvn -q -DskipTests package -f api-gateway/pom.xml`
     - `mvn -q -DskipTests package -f order-service/pom.xml`
     - `mvn -q -DskipTests package -f payment-service/pom.xml`
     - `mvn -q -DskipTests package -f notification-service/pom.xml`
   - O en la raíz con resolución de módulos:
     - `mvn -q -DskipTests -pl api-gateway,order-service,payment-service,notification-service -am package`

3) Construir y levantar servicios
   - `docker compose up -d --build`

4) Verificar salud de servicios
   - Gateway: `curl -i http://localhost:8080/actuator/health`
   - Order: `curl -i http://localhost:8081/actuator/health`
   - Payment: `curl -i http://localhost:8082/actuator/health`
   - Notification: `curl -i http://localhost:8083/actuator/health`

5) Seguir logs y depurar
   - Todos: `docker compose logs -f`
   - Por servicio: `docker compose logs -f api-gateway`

6) Apagar y limpiar (opcional)
   - Detener: `docker compose down`
   - Detener y borrar volúmenes: `docker compose down -v`

Puertos locales por defecto
- `8080` Gateway
- `8081` Order
- `8082` Payment
- `8083` Notification
- Bases de datos y Kafka usan puertos internos en la red `ecommerce-network`.

## Paso a paso: Kubernetes
1) Verificar acceso al cluster
   - `kubectl cluster-info && kubectl get ns`
   - Debes ver el namespace `ecommerce` (se crea al aplicar la base).

2) Construir imágenes localmente (si no existen)
   - `docker build -t ecommerce/api-gateway:1.0.0 -f api-gateway/Dockerfile .`
   - `docker build -t ecommerce/order-service:1.0.0 -f order-service/Dockerfile .`
   - `docker build -t ecommerce/payment-service:1.0.0 -f payment-service/Dockerfile .`
   - `docker build -t ecommerce/notification-service:1.0.0 -f notification-service/Dockerfile .`
   - Nota: en clústeres locales (kind/minikube), puede ser necesario cargar las imágenes en los nodos.

3) Aplicar manifiestos base con Kustomize
   - `kubectl apply -k k8s/base`

4) Comprobar recursos y estado
   - `kubectl -n ecommerce get svc,deploy,statefulset,pods`
   - Esperar los rollouts: `kubectl -n ecommerce rollout status deploy/api-gateway`
   - Repetir para otros: `deploy/notification-service`, `deploy/order-service`, `deploy/payment-service`

5) Acceder al Gateway
   - NodePort: `curl -i http://<NODE_IP>:30080/actuator/health`
   - Alternativo (port-forward): `kubectl -n ecommerce port-forward svc/api-gateway 30080:8080`

6) Revisar logs (diagnóstico)
   - `kubectl -n ecommerce logs deploy/api-gateway`
   - `kubectl -n ecommerce logs deploy/notification-service`

7) Eliminar recursos (limpieza)
   - `kubectl delete -k k8s/base`

### Notas de configuración (K8s)
- Los Deployments usan `SPRING_PROFILES_ACTIVE=k8s` y exponen `/actuator/health` en su readiness.
- Redis se descubre por `SPRING_REDIS_HOST` y/o `SPRING_DATA_REDIS_HOST` apuntando a `redis` (Service ClusterIP).
- Cada servicio referencia sus bases de datos por nombre DNS del Service en el namespace `ecommerce`.

## APIs y documentación
- Especificaciones OpenAPI en `docs/api/*` (mantener sincronizadas con controladores y DTOs).
- Colección Postman: `docs/api/postman-collection.json` (usa `X-Correlation-Id` autogenerado en pre-request y variables `baseUrl*`).
- Trazabilidad: todos los endpoints aceptan `X-Correlation-Id`; consulta eventos por correlación en Order/Payment/Notification.
- Convenciones y estándares: `docs/estandares-y-convenciones.md`.
- ADRs clave: `docs/ADRs/*.md` (Clean Architecture, Kafka, Error Handling, Event Sourcing/Outbox, Puertos).

## Troubleshooting
- Gateway/servicios `DOWN` por Redis:
  - Validar `redis` en Kubernetes: `kubectl -n ecommerce get svc redis -o wide && kubectl -n ecommerce get pods -l app=redis`
  - En Docker: `docker compose logs -f redis`
- Readiness `CrashLoopBackOff` / `connection refused`:
  - Aumentar `initialDelaySeconds` y `timeoutSeconds` del readiness (ya aplicado para `notification-service`).
  - Validar puertos y endpoints: `curl -i http://localhost:<puerto>/actuator/health`
- Images no disponibles / `ImagePullBackOff`:
  - Asegurar build local: `docker build -t ecommerce/<servicio>:1.0.0 -f <servicio>/Dockerfile .`
  - Verificar `imagePullPolicy: IfNotPresent` y disponibilidad en nodo.
- Acceso a Gateway en Kubernetes:
  - Usar `NodePort 30080` o `port-forward` según el entorno.

## Desarrollo
- Estilo y convenciones en `docs/estandares-y-convenciones.md`.
- Guía de onboarding: `docs/onboarding-desarrolladores.md`.
- Pruebas unitarias e integración:
  - JUnit 5 y Reactor Test en módulos reactivos (`payment-service`).
  - Ejecutar por módulo: `mvn test -pl <servicio>` o en la raíz con `-pl`.
  - Testcontainers disponible para integración donde aplique.
  - Scripts de apoyo en `scripts/` (`run_all_tests.py`, `integration_test.py`, `performance_test.py`).
- Build local por servicio:
  - `mvn clean package -DskipTests` en cada módulo.
  - O en la raíz: `mvn -q -DskipTests -pl api-gateway,order-service,payment-service,notification-service -am package`.
  - Ejecutar con Docker según `docker-compose.yml`.

### Repositorio y flujo Git (Gitflow + Conventional Commits)

- Modelo de ramas (Gitflow simplificado):
  - `main`: línea de producción; solo merges de `release/*` y `hotfix/*`.
  - `develop`: integración de features. Crear si no existe: `git checkout -b develop && git push -u origin develop`.
  - `feature/<tema>`: ramas de desarrollo partiendo de `develop`.
  - `release/x.y.z`: preparación de release desde `develop` hacia `main`.
  - `hotfix/x.y.z`: corrección urgente partiendo de `main` y merge a `main` y `develop`.

- Flujo de contribución:
  - Actualiza `develop`: `git checkout develop && git pull`.
  - Crea rama: `git checkout -b feature/<tema>`.
  - Commits atómicos siguiendo Conventional Commits (ver abajo).
  - `git push -u origin feature/<tema>` y abre PR hacia `develop`.
  - Requiere al menos 1 code review y CI en verde para merge.
  - Para publicar, crea `release/x.y.z` desde `develop` y mergea a `main`.

- Convenciones de Commits (Conventional Commits):
  - Formato: `type(scope)!: mensaje breve` (máx. ~72 caracteres).
  - Tipos: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`, `build`, `ci`, `perf`, `revert`.
  - Reglas:
    - Mensaje en modo imperativo y conciso.
    - Usa `scope` para el módulo: `order`, `payment`, `notification`, `gateway`, `k8s`, `docs`, etc.
    - Commits atómicos: un cambio lógico por commit.
    - Breaking change: añade `!` tras el scope y explica en footer.
  - Ejemplos:
    - `feat(order): crear endpoint de creación de orden`
    - `fix(payment): corregir manejo de timeout en WebClient`
    - `docs(readme): añadir sección de Gitflow`
    - `chore(ci): publicar artefactos JaCoCo en workflow`
    - `refactor(notification)!: unificar contratos de eventos\n\nBREAKING CHANGE: cambia el payload de NotificationEvent`

- Versionado y tags (opcional):
  - Tag de release: `git tag -a v1.0.0 -m "release 1.0.0" && git push --tags`.
  - Mantener CHANGELOG si se desea, basado en Conventional Commits.

### Cobertura de Pruebas (JaCoCo)
- Genera reportes de cobertura al correr tests:
  - En la raíz: `mvn clean test -pl api-gateway,order-service,payment-service,notification-service -am`
  - Por módulo: `mvn clean test -f <servicio>/pom.xml`
- Reportes HTML por módulo en `target/site/jacoco/index.html`:
  - `api-gateway/target/site/jacoco/index.html`
  - `order-service/target/site/jacoco/index.html`
  - `payment-service/target/site/jacoco/index.html`
  - `notification-service/target/site/jacoco/index.html`
- Umbral mínimo aplicado en `mvn verify`:
  - 70% de cobertura de líneas sobre paquetes `com.ecommerce.*.domain.*`
  - Exclusiones típicas: `**/*Application.class`, `**/config/**`, `**/dto/**`, `**/entity/**`, `**/infrastructure/**`
- En CI/Local, usa `mvn -q verify` para fallar el build si el umbral no se cumple.

#### Reporte agregado
- Genera reporte consolidado en la raíz al ejecutar `mvn -q verify`:
  - `target/site/jacoco-aggregate/index.html`
- Útil para visualizar cobertura global del monorepo y revisar tendencias.

#### CI y badges (opcional)
- Workflow de CI ejecuta `mvn -q verify` y publica artefactos de cobertura.
- Para badges automáticos, integra con Codecov o SonarCloud:
  - Codecov: habilita la app en GitHub y configura `CODECOV_TOKEN` como secret.
  - SonarCloud: define proyecto y usa el scanner Maven en el workflow.

### Notas específicas de `payment-service`
- En desarrollo, el procesamiento de pagos simula latencias con `Thread.sleep`; las pruebas reactivas pueden tardar unos segundos.
- Los `OrderId` son UUID válidos; los tests deben usar `OrderId.of(UUID.randomUUID())` o cadenas UUID.

## Licencia
- Este repositorio no incluye un archivo de licencia explícito. Uso académico/demostrativo.