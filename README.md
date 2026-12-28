# Package Flight Routing

Aplicación web que planifica el envío de paquetes por avión entre 30 aeropuertos y simula la operación en un mapa. A cada envío le asigna una ruta de vuelos que respeta los plazos de entrega y la capacidad de los aviones y de los almacenes.

## Qué hace

- Registra envíos a mano o los importa desde archivos de texto.
- Planifica las rutas, directas o con escalas, con un algoritmo de colonia de hormigas (ACO).
- Muestra en un mapa los vuelos y la ocupación de los almacenes.
- Simula una semana de operación, o continúa hasta el colapso logístico: el primer envío que no se puede entregar a tiempo.
- Genera un reporte en PDF de los envíos planificados.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| Backend | Java 25, Spring Boot 3.5, Spring Data JPA, SQLite, iText |
| Frontend | React 18, Vite 5, Material UI, Leaflet |

## Requisitos

- JDK 25, con la variable `JAVA_HOME` apuntando a su carpeta.
- Node.js con npm (probado con Node 24).

No hace falta instalar Maven ni una base de datos: el proyecto incluye el Maven Wrapper y usa SQLite.

## Cómo ejecutarlo

Los comandos son para PowerShell. El backend y el frontend necesitan una terminal cada uno.

### 1. Backend

```powershell
cd springboot-backend
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080/api`.

> **Importante:** la base de datos `redex.db` se borra y se crea de nuevo en cada arranque. El archivo está versionado, así que aparecerá como modificado: no lo incluyas en tus commits.

### 2. Datos iniciales

Con el backend en marcha, carga los aeropuertos y los vuelos. Ninguna pantalla lo hace por ti, y hay que repetirlo cada vez que se reinicia el backend:

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/api/cargarDatosDesdeArchivosVuelosAeropuerto/2024-06-16/10
```

La fecha es el primer día con vuelos y el número, cuántos días más se cargan. Incluye al menos tres días después del último envío que quieras planificar; para simular una semana, usa 10. Volver a cargar los datos borra los envíos y vacía los almacenes.

### 3. Frontend

```powershell
cd react-frontend
npm install
npm run dev
```

Abre `http://localhost:5173`. El backend solo acepta peticiones del navegador desde esa dirección.

### 4. Simular

1. En **Simulation**, añade los archivos de envíos y pulsa **Cargar**.
2. Elige el tipo y una fecha de inicio que tenga vuelos cargados. Se interpreta como hora GMT.
3. Pulsa **Simular** y, en el mapa, **Start**.

Cada segundo real equivale a 2 minutos simulados, así que una semana dura unos 84 minutos. Los envíos se planifican cada 30 segundos. Ambos tipos de simulación se detienen con el primer envío rechazado y muestran un resumen.

## Archivos de envíos

Cada línea es un envío:

```text
SKBO-000000001-20240617-10:00-SPIM:03
```

Significa: desde `SKBO` (Bogotá), envío número 1, el 17/06/2024 a las 10:00 hora local, hacia `SPIM` (Lima), con 3 paquetes.

Los aeropuertos deben estar en [la lista de 30](springboot-backend/src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt). Un solo código desconocido hace fallar la importación del archivo completo. Algunos archivos de ejemplo de la carpeta `data` usan aeropuertos que ya no están en la lista.

## Cómo se planifica un envío

- **Plazo:** un día si el origen y el destino están en el mismo continente, y dos si no.
- **Vuelos:** entre los vuelos posibles de un tramo se elige el que llega antes. Si hay un vuelo directo válido, se usa.
- **Almacenes:** un paquete ocupa sitio en el origen y en cada escala hasta que sale su vuelo, y una hora en el destino. Ese tiempo es la constante `HORAS_EN_DESTINO` de [ACO.java](springboot-backend/src/main/java/pe/edu/pucp/redex/algorithm/aco/ACO.java).
- **Envíos grandes:** si no caben juntos, los paquetes viajan por separado. Si alguno se queda sin ruta, se rechaza el envío completo y se libera su espacio.

Todos los almacenes admiten 850 paquetes y todos los vuelos, 120. Son valores fijos en el código: las capacidades de los archivos no se usan.

## Pruebas

```powershell
cd springboot-backend
.\mvnw.cmd test
```

Usan su propia base de datos y no modifican `redex.db`. El frontend no tiene pruebas automáticas.

## Estructura

```text
springboot-backend/   API, planificador y datos de ejemplo
  src/main/java/pe/edu/pucp/redex/
    algorithm/aco/    Planificador en uso
    algorithm/        Otros algoritmos probados: A*, genético y recocido simulado
    controller/       Endpoints de la API
    data/             Aeropuertos, planes de vuelo y envíos
react-frontend/       Interfaz web
  src/Pages/          Pantallas
  src/Api/            Llamadas al backend
```

## Limitaciones conocidas

- No hay inicio de sesión: el botón entra directamente.
- La búsqueda por número de rastreo y los dashboards no están implementados.
- Al borrar la fecha de la simulación para escribir otra, el campo da un error. Usa el calendario.
- Las peticiones que modifican datos se atienden de una en una: mientras se planifica una tanda grande, las demás esperan.
- `POST /pruebas/simularColapso` no termina nunca. La interfaz no lo usa.
- `GET /vuelos/listarVuelosDTO` y `GET /envios/listarDetalleEnvioDTO/{id}` devuelven un error 500.

## Equipo y origen

Nació en 2024 como proyecto de equipo en la Pontificia Universidad Católica del Perú (PUCP). El historial de Git conserva los commits de todos sus autores:

- [gabo52](https://github.com/gabo52)
- [AVTong](https://github.com/AVTong)
- isaiBr
- [RanulfoMurillo](https://github.com/RanulfoMurillo) (también como gerardomurillo)

Este repositorio es una copia del original para seguir mejorándolo.
