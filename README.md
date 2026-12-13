# TP-DESO-Grupo02
Trabajo Practico de Desarollo de Software 2026-UTN Santa Fe

# Integrantes
- Williams Condori
- Faustino VanOpstal
- Lucas Dalosto
- Brian Briani
- Alex Melgratti

## Requisitos

- Docker Desktop con Docker Compose.
- Java 25 y Node.js/npm. El repositorio no fija una versión de Node.js ni de npm.

## Tecnologías y versiones

Las dependencias de Spring sin versión explícita usan las versiones administradas por `spring-boot-starter-parent`.

| Área | Tecnología | Versión |
|---|---|---|
| Backend | Java | 25 |
| Backend | Spring Boot | 4.1.2 |
| Backend | Maven Wrapper | Incluido en el repositorio |
| Frontend | Next.js | 16.4.6 |
| Frontend | React / React DOM | 19.3.0 |
| Frontend | Tailwind CSS | 4.3.3 |
| Base de datos | PostgreSQL | 18.6 |
| Autenticación | OpenLDAP | 1.5.0 |
| Entorno | Docker Compose | Se requiere Docker Desktop; la versión no está fijada en el repositorio |

### Dependencias del backend Spring Boot

#### Ejecución

| Dependencia | Uso |
|---|---|
| `spring-boot-starter-data-jpa` | Persistencia y acceso a datos con JPA/Hibernate |
| `spring-boot-starter-webmvc` | API HTTP y controladores web |
| `spring-boot-starter-validation` | Validación de solicitudes y datos |
| `spring-boot-starter-security` | Autenticación y autorización |
| `spring-security-ldap` | Autenticación de consultores contra LDAP |
| `org.postgresql:postgresql` | Driver JDBC para PostgreSQL |
| `org.apache.commons:commons-csv` 1.14.0 | Lectura e importación de archivos CSV |
| `spring-boot-devtools` | Herramientas de desarrollo; dependencia opcional de ejecución |
| `org.projectlombok:lombok` | Generación de código repetitivo durante la compilación; dependencia opcional |

#### Pruebas

| Dependencia | Uso |
|---|---|
| `spring-security-test` | Utilidades para probar la configuración de seguridad |
| `spring-boot-starter-data-jpa-test` | Pruebas de persistencia JPA |
| `spring-boot-starter-webmvc-test` | Pruebas de controladores MVC |
| `spring-boot-testcontainers` | Integración de Spring Boot con Testcontainers |
| `org.testcontainers:testcontainers-postgresql` | PostgreSQL aislado para pruebas de integración |

#### Herramientas de compilación y cobertura

- `spring-boot-maven-plugin`: ejecución y empaquetado de la aplicación Spring Boot.
- `maven-compiler-plugin`: compilación de código Java y procesamiento de anotaciones de Lombok.
- JaCoCo 0.8.14: generación del reporte y verificación de cobertura.

### Dependencias principales del frontend

| Paquete | Versión |
|---|---|
| `next` | 16.4.6 |
| `react` / `react-dom` | 19.3.0 |
| `tailwindcss` / `@tailwindcss/turbopack` | 4.3.3 |
| `eslint` | `^9` |
| `eslint-config-next` | 16.4.6 |
| `babel-plugin-react-compiler` | 1.0.0 |

Las versiones se pueden consultar en [pom.xml](./pom.xml), [package.json del frontend](./frontend/my-app/package.json) y [docker-compose.yml](./docker-compose.yml).

## Pruebas unitarias y cobertura

Ejecutá las pruebas unitarias de los tres servicios con cobertura exigida desde la raíz:

```bash
./mvnw -Dtest=CandidatoAuthServiceTest,GestorCompetenciaTest,GestorFactorTest verify
```

JaCoCo valida que `CandidatoAuthService`, `GestorCompetencia` y `GestorFactor` tengan al menos un 80% de cobertura de líneas cada uno. El reporte HTML se genera en `target/site/jacoco/index.html`. Para ejecutar toda la suite de pruebas, usá `./mvnw verify`.

## Iniciar PostgreSQL y LDAP con Docker

La primera vez, asegurate de que Docker esté iniciado. Desde la carpeta raíz del repositorio, ejecutá:

```bash
docker compose up -d
docker compose ps
```

PostgreSQL queda disponible en `localhost:5433` (el puerto interno de PostgreSQL en Docker sigue siendo `5432`), con la base `gestion_evaluaciones` y el usuario/contraseña `admin`/`admin`. Se usa el puerto `5433` del equipo para evitar conflictos con una instalación local de PostgreSQL que ya ocupe `5432`. Docker guarda los datos en un volumen persistente llamado `tpimplementacion-cuestionario-postgres-data`; detener o recrear el contenedor no borra ese volumen.

El servicio LDAP también se inicia con Compose y escucha en `localhost:1389`. Usa el dominio `dc=capitalhumano,dc=com,dc=ar` y carga los usuarios de desarrollo desde `ldap/consultores.ldif`. La cuenta de prueba es `JPEREZ` con contraseña `Clave123`; es solo para desarrollo.

El candidato no inicia sesión con una contraseña propia: debe ingresar el tipo y número de documento junto con la clave del cuestionario. Para que funcione, iniciá PostgreSQL y cargá los datos de ejemplo que incluyen el fixture CU-026.

Los mismos comandos están disponibles en PowerShell:

```powershell
docker compose up -d
docker compose ps
```

### Cada vez que prendas la computadora

1. Iniciá Docker Desktop y esperá a que quede listo.
2. Desde la raíz del proyecto, ejecutá `docker compose up -d`.
3. Iniciá el backend y el frontend siguiendo las secciones de abajo. Dejá abiertas las terminales donde se ejecutan.

No hace falta volver a cargar los datos de ejemplo: permanecen guardados en el volumen de Docker.

Para detener la base sin borrar los datos:

```bash
docker compose down
```

```powershell
docker compose down
```

También podés dejar Docker Desktop y los contenedores encendidos al cerrar el proyecto. Si detenés los servicios con `docker compose down`, la próxima vez `docker compose up -d` los vuelve a iniciar con los mismos datos. **No ejecutes `docker compose down -v`: borraría los volúmenes y los datos de PostgreSQL y LDAP.**

## Iniciar el backend y crear las tablas

En una terminal Bash, desde la raíz del repositorio:

```bash
export DB_USERNAME=admin
export DB_PASSWORD=admin
export JAVA_TOOL_OPTIONS="-Duser.timezone=UTC"
./mvnw spring-boot:run
```

En PowerShell, desde la raíz del repositorio:

```powershell
$env:DB_USERNAME="admin"
$env:DB_PASSWORD="admin"
$env:JAVA_TOOL_OPTIONS="-Duser.timezone=UTC"
.\mvnw.cmd spring-boot:run
```

La aplicación usa Hibernate con `ddl-auto=update`; al iniciar correctamente, crea o actualiza las tablas. Confirmá que aparezca `Started TrabajointegradorApplication` y dejá esta terminal ejecutándose.

## Cargar los datos de ejemplo

**La carga de datos de ejemplo se hace una sola vez por base nueva; no se repite al prender la computadora.** Después de que el backend haya iniciado correctamente al menos una vez y creado las tablas, abrí otra terminal en la raíz y ejecutá el bloque Bash o PowerShell que corresponda:

```bash
container_id="$(docker compose ps -q postgres)"
docker cp ./inicializar_db_postgres.txt "$container_id:/tmp/inicializar_db_postgres.txt"
docker compose exec -T postgres psql -U admin -d gestion_evaluaciones \
  -v ON_ERROR_STOP=1 -f /tmp/inicializar_db_postgres.txt
```

```powershell
$containerId = docker compose ps -q postgres
docker cp .\inicializar_db_postgres.txt "${containerId}:/tmp/inicializar_db_postgres.txt"
docker compose exec -T postgres psql -U admin -d gestion_evaluaciones -v ON_ERROR_STOP=1 -f /tmp/inicializar_db_postgres.txt
```

El archivo inserta datos de demostración, las evaluaciones asociadas a sus puestos y el fixture del CU-026 (`T0260001`). Los cuestionarios se asocian a una evaluación (`id_evaluacion`), y la evaluación identifica el puesto y su número. No crea ni elimina tablas. Puede volver a ejecutarse si necesitás restaurar los datos de prueba; el fixture CU-026 se reinicia para poder repetir el flujo. Para ejecutar solo ese fixture, existe `src/main/resources/db/manual/prueba_cu026.sql`; se carga de la misma manera, reemplazando `inicializar_db_postgres.txt` por `prueba_cu026.sql` en los comandos.

## Iniciar el frontend

En otra terminal Bash:

```bash
cd frontend/my-app
npm install
npm run dev
```

En PowerShell:

```powershell
cd frontend\my-app
npm install
npm.cmd run dev
```

`npm install` se ejecuta la primera vez, o cuando cambian las dependencias del frontend. En los siguientes inicios, basta con `cd frontend\my-app` y `npm.cmd run dev`.

El frontend está en `localhost:3000` y el backend en `localhost:8080`. Next.js reenvía las llamadas de `/_backend/*` a `/api/*` del backend; el destino se puede cambiar con `BACKEND_URL` (por defecto, `http://localhost:8080`). El navegador usa la cookie de sesión y no necesita CORS con credenciales.

## Direcciones de la aplicación

- Acceso y selección de perfil: http://localhost:3000/
- Menú del consultor: http://localhost:3000/menu
- Puestos (consultor): http://localhost:3000/api/puestos
- Factores: http://localhost:3000/api/factores
- Preguntas (consultor): http://localhost:3000/api/preguntas
- Importar candidatos (consultor): http://localhost:3000/api/candidatos/importar
- Evaluar candidatos (consultor): http://localhost:3000/api/evaluar
- Orden de mérito (consultor): http://localhost:3000/api/orden-merito
- Instrucciones y respuesta del cuestionario (candidato): ingresá desde el acceso; las pantallas no reciben ni muestran la clave en la URL.


### Credenciales para pruebas manuales

- **Consultor (LDAP):** usuario `JPEREZ`, contraseña `Clave123`.
- **Candidato (fixture CU-026):** tipo de documento `DNI`, número `99002601`, clave del cuestionario `T0260001`.
