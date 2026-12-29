<div align="center">

<img src="docs/img/banner.svg" alt="Package Flight Routing: rutas de paquetes entre 30 aeropuertos, en un mapa" width="100%">

<br>

![Java 25](https://img.shields.io/badge/Java-25-6C3B3F?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React 18](https://img.shields.io/badge/React-18-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![Leaflet](https://img.shields.io/badge/Leaflet-mapa-199900?style=for-the-badge&logo=leaflet&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-datos-003B57?style=for-the-badge&logo=sqlite&logoColor=white)

**Planifica el envío de paquetes por avión y mira la operación en un mapa, hasta que colapse.**

[Qué hace](#-qué-hace) · [Cómo funciona](#-cómo-funciona) · [Empezar](#-empezar) · [Simular](#-simular) · [Equipo](#-equipo)

</div>

![Simulación en marcha: decenas de aviones vuelan entre América, Europa y Asia, con colores según su ocupación](docs/img/simulacion.jpg)

<div align="center"><sub>240 envíos de prueba en plena simulación. Verde, amarillo y rojo indican lo llenos que van aviones y almacenes. Mapa © <a href="https://www.openstreetmap.org/copyright">colaboradores de OpenStreetMap</a>.</sub></div>

## ✨ Qué hace

| Función | Detalle |
|---|---|
| 📦 **Registra envíos** | A mano o importando archivos de texto |
| 🧭 **Planifica rutas** | Directas o con escalas, según plazos, vuelos y almacenes |
| 🗺️ **Simula en el mapa** | Una semana de operación, o hasta el colapso logístico |
| 🔎 **Rastrea envíos** | Dónde está cada uno y qué vuelos toma, buscando su número en la portada |
| 📊 **Muestra la operación** | Un inicio con lo que pasa ahora y un panel con gráficos de envíos, rutas, vuelos y almacenes |
| 📄 **Genera reportes** | Un PDF con los envíos planificados |

<table>
<tr>
<td width="50%"><img src="docs/img/ruta.jpg" alt="Ventana con la ruta de un paquete de Zagreb a Asunción, con escala en Ámsterdam"></td>
<td width="50%"><img src="docs/img/colapso.jpg" alt="Resumen final de una simulación que terminó en colapso"></td>
</tr>
<tr>
<td align="center"><b>La ruta de cada paquete</b></td>
<td align="center"><b>El momento del colapso</b></td>
</tr>
</table>

![Panel con las cifras de los envíos y cuatro gráficos: envíos por día, rutas con más envíos, almacenes más llenos y ocupación de los vuelos](docs/img/panel.jpg)

<div align="center"><sub>El panel, con 725 envíos de prueba. Se puede filtrar por fechas.</sub></div>

## 🧭 Cómo funciona

Para cada envío, una **búsqueda exacta** encuentra la ruta que llega antes, directa o con escalas. Recorre los vuelos una sola vez, por hora de salida, y anota a qué aeropuertos se puede llegar y cuándo. Una escala solo se usa si adelanta la llegada más de 30 minutos; si no, se prefiere la ruta con menos vuelos. Es la mejor ruta para cada envío por separado, no para el conjunto.

```mermaid
flowchart TD
    E([Llega un envío]) --> H["Se busca la ruta que llega<br/>antes, sin escalas inútiles"]
    H --> V{"¿Hay ruta a tiempo<br/>y con espacio?"}
    V -->|Sí| R["Se reserva<br/>su espacio"]
    V -->|No| S["Cada paquete busca<br/>y reserva su ruta"]
    S --> T{"¿Todos la<br/>encuentran?"}
    T -->|Sí| OK
    T -->|No| L["Se libera el<br/>espacio reservado"]
    R --> OK([Planificado])
    L --> X([Rechazado])
    classDef bien fill:#2e7d32,stroke:#1b5e20,color:#fff
    classDef mal fill:#b3261e,stroke:#7f1d1d,color:#fff
    classDef inicio fill:#6c3b3f,stroke:#2a1417,color:#fff
    class OK bien
    class X mal
    class E inicio
```

| Regla | Valor |
|---|---|
| ⏱️ Plazo de entrega | 1 día en el mismo continente, 2 entre continentes, a la misma hora local del destino |
| ✈️ Capacidad de cada vuelo | 120 paquetes |
| 🏢 Capacidad de cada almacén | 850 paquetes |
| 🛬 Espera en el destino | 1 hora ocupando almacén (se cuentan horas de reloj completas) |

- Un envío que no cabe junto en una ruta se reparte: cada paquete busca la suya.
- Las capacidades son valores fijos en el código: las de los archivos no se usan. La espera es la constante `HORAS_EN_DESTINO` de [SistemaVuelos.java](springboot-backend/src/main/java/pe/edu/pucp/redex/algorithm/aco/SistemaVuelos.java).

El mínimo por escala se cambia en [application.properties](springboot-backend/src/main/resources/application.properties), con `redex.ahorro-minimo-por-escala=30m`. Con `0m` gana siempre la ruta que llega antes.

### 🐜 Alternativa: colonia de hormigas

El algoritmo original del equipo sigue disponible, en una versión mejorada. Parte del vuelo directo que llega antes, y varias «hormigas» exploran otras rutas: las que llegan antes dejan más rastro para las siguientes. Para usarlo, cambia esta línea del mismo archivo:

```properties
redex.algoritmo=hormigas
```

| 2000 envíos al azar al día, durante 2 días | Búsqueda exacta | Hormigas |
|---|---|---|
| Entrega media | **818 min** | 884 min |
| Vuelos por envío | 1,35 | **1,15** |

### Arquitectura

```mermaid
flowchart LR
    U([Usuario]) --> F["Interfaz web<br/>React"]
    F --- M["Mapa<br/>Leaflet"]
    F <-->|API REST| A["Servidor<br/>Spring Boot"]
    T[/"Aeropuertos,<br/>vuelos y envíos"/] --> A
    A --> P["Planificador"]
    A --> R["Reporte<br/>PDF"]
    A <--> D[(SQLite)]
    classDef marca fill:#6c3b3f,stroke:#2a1417,color:#fff
    class F,A,P marca
```

## 🚀 Empezar

**Necesitas** el JDK 25, con `JAVA_HOME` apuntando a su carpeta, y Node.js con npm (probado con Node 24). No hace falta instalar Maven ni una base de datos.

Los comandos son para PowerShell. El backend y el frontend necesitan una terminal cada uno.

Primero, descarga el proyecto:

```powershell
git clone https://github.com/gabo52/flight-package-routing.git
cd flight-package-routing
```

### 1. Arranca el backend

```powershell
cd springboot-backend
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080/api` y solo acepta conexiones de tu propio equipo.

> [!NOTE]
> Los datos se guardan en `springboot-backend/redex.db` y se conservan entre arranques. El archivo no está en Git: se crea solo la primera vez.

### 2. Arranca el frontend

```powershell
cd react-frontend
npm install
npm run dev
```

Abre `http://localhost:5173`. El backend solo acepta peticiones del navegador desde esa dirección, así que el puerto 5173 debe estar libre.

### 3. Carga aeropuertos y vuelos

La primera vez, pulsa **Cargar vuelos** en la página de inicio: carga los de las próximas dos semanas. Cuando necesites otras fechas, hazlo con este comando:

```powershell
$hoy = Get-Date -Format yyyy-MM-dd
Invoke-RestMethod -Method Post "http://localhost:8080/api/cargarDatosDesdeArchivosVuelosAeropuerto/$hoy/14"
```

La fecha es el primer día con vuelos y el número, cuántos días más se cargan. Con estos valores puedes simular una semana desde hoy y registrar envíos a mano, que salen en el momento de crearlos. Para otras fechas, incluye al menos tres días después del último envío.

Volver a cargar los datos borra los envíos y vacía los almacenes.

## 🎮 Simular

Si no tienes un archivo de envíos, crea uno al azar. Con el backend en marcha y los vuelos cargados:

```powershell
cd react-frontend
node scripts/crear-envios.mjs
```

Guarda en `react-frontend/envios-ejemplo.txt` 150 envíos para las próximas 12 horas. Añade un número al final para crear otra cantidad.

1. En **Simulación**, añade el archivo y pulsa **Cargar**.
2. Elige el tipo y una fecha de inicio que tenga vuelos cargados y sea anterior a los envíos. Está en hora GMT, como el resto de horarios del mapa.
3. Pulsa **Simular** y, en el mapa, **Iniciar**.

Cada segundo real equivale a **2 minutos simulados**, así que una semana dura unos 84 minutos. Los envíos se planifican cada 30 segundos. Ambos tipos de simulación se detienen con el primer envío rechazado, muestran un resumen y descargan el reporte si hay envíos planificados.

El resumen distingue por qué terminó:

- **Finalizado:** acabó la semana sin rechazos.
- **Colapso:** ya no queda espacio en los vuelos o almacenes.
- **Detenida, sin colapso:** ningún vuelo cargado llega a tiempo. Carga vuelos de esas fechas.
- **Sin comprobar:** el servidor no respondió a la última revisión.

También puedes planificar de golpe todos los envíos pendientes, sin mapa. Se detiene con el primer rechazado y dice cuándo y por qué ocurrió:

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/api/pruebas/simularColapso
```

### Archivos de envíos

Cada línea es un envío:

```text
SKBO-000000001-20240617-10:00-SPIM:03
```

| `SKBO` | `000000001` | `20240617` | `10:00` | `SPIM` | `03` |
|---|---|---|---|---|---|
| Origen (Bogotá) | Número de envío | Fecha | Hora local | Destino (Lima) | Paquetes |

> [!TIP]
> Usa solo códigos de [la lista de 30 aeropuertos](springboot-backend/src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt): uno desconocido hace fallar la importación completa, igual que un envío sin paquetes o con el mismo origen y destino. Por eso ningún archivo de envíos de la carpeta `data` se puede importar tal cual: todos incluyen aeropuertos que ya no están en la lista.

## 🧪 Pruebas

```powershell
cd springboot-backend
.\mvnw.cmd test
```

Usan su propia base de datos y no modifican `redex.db`. El frontend no tiene pruebas automáticas.

## 📁 Estructura

```text
springboot-backend/   API, planificador y datos de ejemplo
  src/main/java/pe/edu/pucp/redex/
    algorithm/        Planificador y búsqueda exacta
    algorithm/aco/    Vuelos, reglas de capacidad y colonia de hormigas
    algorithm/...     Otros intentos, sin usar: A*, genético y recocido simulado
    controller/       Endpoints de la API
    data/             Aeropuertos, planes de vuelo y envíos
react-frontend/       Interfaz web
  src/Pages/          Pantallas
  src/Api/            Llamadas al backend
  scripts/            Generador de envíos de ejemplo
docs/img/             Imágenes de este README
```

<details>
<summary><b>⚠️ Limitaciones conocidas</b></summary>

- No hay inicio de sesión: el botón entra directamente y la API no pide identificarse. Por eso el backend solo escucha en tu equipo (`server.address` en [application.properties](springboot-backend/src/main/resources/application.properties)).
- Está pensado para usarse en local: la dirección del backend está escrita en [src/Api](react-frontend/src/Api), y la del frontend, en [SpringbootBackendApplication.java](springboot-backend/src/main/java/pe/edu/pucp/redex/SpringbootBackendApplication.java).
- La hora de cada aeropuerto es fija y en horas enteras: no tiene en cuenta el horario de invierno ni las medias horas, como la de Delhi.
- El rastreo dice dónde está el envío a la hora actual, no a la de la simulación.
- Repetir una simulación en un periodo que ya tuvo rechazos la detiene en la primera revisión. Recarga los datos para empezar de cero.
- Las peticiones que modifican datos se atienden de una en una. Si una espera más de un minuto, o ya hay 20 esperando, recibe un error 503.

</details>

## 👥 Equipo

Nació en 2024 como proyecto de equipo en la Pontificia Universidad Católica del Perú (PUCP). El historial de Git conserva los commits de todos sus autores; los que solo estaban en ramas antiguas se guardan en las etiquetas `archivo/*`:

**[gabo52](https://github.com/gabo52)** · **[AVTong](https://github.com/AVTong)** · **[isaiBr](https://github.com/isaiBr)** · **[RanulfoMurillo](https://github.com/RanulfoMurillo)** · **[GerardoMurillo](https://github.com/GerardoMurillo)**

Este repositorio es una copia del original para seguir mejorándolo.
