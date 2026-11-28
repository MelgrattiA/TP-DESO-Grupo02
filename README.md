# TrabajoPracticoDiseño
Trabajo Practico de Diseño de Sistemas entrega 7 y 8

## Requisitos

- Docker Desktop con Docker Compose.
- Java compatible con el proyecto y Node.js/npm.

## Iniciar PostgreSQL con Docker

Desde la carpeta raíz del repositorio:

```powershell
docker compose up -d
docker compose ps
```

PostgreSQL queda disponible en `localhost:5432`, con la base `gestion_evaluaciones` y el usuario/contraseña `admin`/`admin`. Docker guarda los datos en un volumen persistente llamado `tpimplementacion-cuestionario-postgres-data`; detener o recrear el contenedor no borra ese volumen.

Para detener la base sin borrar los datos:

```powershell
docker compose down
```

No uses `docker compose down -v` salvo que quieras borrar también el volumen y todos los datos guardados.

## Iniciar el backend y crear las tablas

En una terminal, desde la raíz del repositorio:

```powershell
$env:DB_USERNAME="admin"
$env:DB_PASSWORD="admin"
$env:JAVA_TOOL_OPTIONS="-Duser.timezone=UTC"
.\mvnw.cmd spring-boot:run
```

La aplicación usa Hibernate con `ddl-auto=update`; al iniciar correctamente, crea o actualiza las tablas. Dejá esta terminal ejecutándose.

## Cargar los datos de ejemplo

**La carga de datos no se hace automáticamente.** Después de que el backend haya iniciado al menos una vez y creado las tablas, abrí otra terminal PowerShell en la raíz y ejecutá:

```powershell
$containerId = docker compose ps -q postgres
docker cp .\inicializar_db_postgres.txt "${containerId}:/tmp/inicializar_db_postgres.txt"
docker compose exec -T postgres psql -U admin -d gestion_evaluaciones -v ON_ERROR_STOP=1 -f /tmp/inicializar_db_postgres.txt
```

El archivo inserta datos de demostración y el fixture del CU026 (`T0260001`). Puede volver a ejecutarse para restaurar ese fixture; no crea ni elimina tablas. Para ejecutar solo el fixture CU026, existe `src/main/resources/db/manual/prueba_cu026.sql`; se carga de la misma manera, reemplazando el nombre del archivo en los dos comandos.

## Iniciar el frontend

En otra terminal:

```powershell
cd frontend\my-app
npm install
npm.cmd run dev
```

## Direcciones de la aplicación

- Evaluaciones: http://localhost:3000/api/evaluar
- Preguntas: http://localhost:3000/api/preguntas
- Orden de mérito: http://localhost:3000/api/orden-merito
- Completar cuestionario: http://localhost:3000/api/cuestionario/instrucciones?clave=T0260001
