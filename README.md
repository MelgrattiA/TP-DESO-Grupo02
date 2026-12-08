# TP-DESO-Grupo02
Trabajo Practico de Diseño de Sistemas entrega 7 y 8

## Requisitos

- Docker Desktop con Docker Compose.
- Java compatible con el proyecto y Node.js/npm.

## Iniciar PostgreSQL con Docker

La primera vez, asegurate de que Docker Desktop esté iniciado. Luego, desde la carpeta raíz del repositorio, ejecutá:

```powershell
docker compose up -d
docker compose ps
```

PostgreSQL queda disponible en `localhost:5433` (el puerto interno de PostgreSQL en Docker sigue siendo `5432`), con la base `gestion_evaluaciones` y el usuario/contraseña `admin`/`admin`. Se usa el puerto `5433` del equipo para evitar conflictos con una instalación local de PostgreSQL que ya ocupe `5432`. Docker guarda los datos en un volumen persistente llamado `tpimplementacion-cuestionario-postgres-data`; detener o recrear el contenedor no borra ese volumen.

### Cada vez que prendas la computadora

1. Iniciá Docker Desktop y esperá a que quede listo.
2. Desde la raíz del proyecto, ejecutá `docker compose up -d`.
3. Iniciá el backend y el frontend siguiendo las secciones de abajo. Dejá abiertas las terminales donde se ejecutan.

No hace falta volver a cargar los datos de ejemplo: permanecen guardados en el volumen de Docker.

Para detener la base sin borrar los datos:

```powershell
docker compose down
```

También podés dejar Docker Desktop y el contenedor encendidos al cerrar el proyecto. Si detenés la base con `docker compose down`, la próxima vez `docker compose up -d` la vuelve a iniciar con los mismos datos. No uses `docker compose down -v` salvo que quieras borrar también el volumen y todos los datos guardados.

## Iniciar el backend y crear las tablas

En una terminal, desde la raíz del repositorio:

```powershell
$env:DB_USERNAME="admin"
$env:DB_PASSWORD="admin"
$env:JAVA_TOOL_OPTIONS="-Duser.timezone=UTC"
.\mvnw.cmd spring-boot:run
```

La aplicación usa Hibernate con `ddl-auto=update`; al iniciar correctamente, crea o actualiza las tablas. Confirmá que aparezca `Started TrabajointegradorApplication` y dejá esta terminal ejecutándose.

## Cargar los datos de ejemplo

**La carga de datos de ejemplo se hace una sola vez por base nueva; no se repite al prender la computadora.** Después de que el backend haya iniciado correctamente al menos una vez y creado las tablas, abrí otra terminal PowerShell en la raíz y ejecutá:

```powershell
$containerId = docker compose ps -q postgres
docker cp .\inicializar_db_postgres.txt "${containerId}:/tmp/inicializar_db_postgres.txt"
docker compose exec -T postgres psql -U admin -d gestion_evaluaciones -v ON_ERROR_STOP=1 -f /tmp/inicializar_db_postgres.txt
```

El archivo inserta datos de demostración, las evaluaciones asociadas a sus puestos y el fixture del CU026 (`T0260001`). Los cuestionarios se asocian a una evaluación (`id_evaluacion`), y la evaluación identifica el puesto y su número. No crea ni elimina tablas. Puede volver a ejecutarse si necesitás restaurar los datos de prueba; el fixture CU026 se reinicia para poder repetir el flujo. Para ejecutar solo ese fixture, existe `src/main/resources/db/manual/prueba_cu026.sql`; se carga de la misma manera, reemplazando `inicializar_db_postgres.txt` por `prueba_cu026.sql` en los comandos.

## Iniciar el frontend

En otra terminal:

```powershell
cd frontend\my-app
npm install
npm.cmd run dev
```

`npm install` se ejecuta la primera vez, o cuando cambian las dependencias del frontend. En los siguientes inicios, basta con `cd frontend\my-app` y `npm.cmd run dev`.

## Direcciones de la aplicación

- Evaluaciones: http://localhost:3000/api/evaluar
- Preguntas: http://localhost:3000/api/preguntas
- Orden de mérito: http://localhost:3000/api/orden-merito
- Acceso al sistema: http://localhost:3000/
- Completar cuestionario: ingresá como candidato desde la pantalla de acceso. Para el fixture, usá DNI `99002601` y la clave de prueba `T0260001`; las instrucciones y respuestas se cargan desde la sesión, sin incluir la clave en la URL.
