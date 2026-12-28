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

<div align="center"><sub>150 envíos de prueba en plena simulación. Verde, amarillo y rojo indican lo llenos que van aviones y almacenes. Mapa © <a href="https://www.openstreetmap.org/copyright">colaboradores de OpenStreetMap</a>.</sub></div>

## ✨ Qué hace

| Función | Detalle |
|---|---|
| 📦 **Registra envíos** | A mano o importando archivos de texto |
| 🧭 **Planifica rutas** | Directas o con escalas, según plazos, vuelos y almacenes |
| 🗺️ **Simula en el mapa** | Una semana de operación, o hasta el colapso logístico |
| 📄 **Genera reportes** | Un PDF con los envíos planificados |

<table>
<tr>
<td width="50%"><img src="docs/img/ruta.jpg" alt="Ventana con la ruta de un paquete de Bogotá a Santiago de Chile"></td>
<td width="50%"><img src="docs/img/colapso.jpg" alt="Resumen final de una simulación que terminó en colapso"></td>
</tr>
<tr>
<td align="center"><b>La ruta de cada paquete</b></td>
<td align="center"><b>El momento del colapso</b></td>
</tr>
</table>

## 🐜 Cómo funciona

Un algoritmo de **colonia de hormigas** (ACO) busca la ruta de cada envío: varias «hormigas» recorren rutas posibles y las de menos horas de vuelo dejan más rastro para las siguientes.

```mermaid
flowchart TD
    E([Llega un envío]) --> H["Las hormigas exploran<br/>rutas posibles"]
    H --> V{"¿Hay ruta a tiempo<br/>y con espacio?"}
    V -->|Sí| R["Se reserva<br/>la mejor ruta"]
    V -->|No| S["Cada paquete busca<br/>y reserva su ruta"]
    S --> T{"¿Todos la<br/>encuentran?"}
    T -->|Sí| OK
    T -->|No| L["Se libera el<br/>espacio reservado"]
    R --> OK([Planificado])
    L --> X([Rechazado: colapso])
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

- Entre los vuelos posibles de un tramo se elige el que llega antes. Si hay un vuelo directo válido, se usa.
- Un envío que no cabe en un solo vuelo se reparte entre varios.
- Las capacidades son valores fijos en el código: las de los archivos no se usan. La espera es la constante `HORAS_EN_DESTINO` de [ACO.java](springboot-backend/src/main/java/pe/edu/pucp/redex/algorithm/aco/ACO.java).

### Arquitectura

```mermaid
flowchart LR
    U([Usuario]) --> F["Interfaz web<br/>React"]
    F --- M["Mapa<br/>Leaflet"]
    F <-->|API REST| A["Servidor<br/>Spring Boot"]
    T[/"Aeropuertos,<br/>vuelos y envíos"/] --> A
    A --> P["Planificador<br/>ACO"]
    A --> R["Reporte<br/>PDF"]
    A <--> D[(SQLite)]
    classDef marca fill:#6c3b3f,stroke:#2a1417,color:#fff
    class F,A,P marca
```

## 🚀 Empezar

**Necesitas** el JDK 25, con `JAVA_HOME` apuntando a su carpeta, y Node.js con npm (probado con Node 24). No hace falta instalar Maven ni una base de datos.

Los comandos son para PowerShell. El backend y el frontend necesitan una terminal cada uno.

### 1. Arranca el backend

```powershell
cd springboot-backend
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080/api`.

> [!WARNING]
> El contenido de la base de datos `redex.db` se borra en cada arranque. El archivo está versionado, así que aparecerá como modificado: no lo incluyas en tus commits.

### 2. Carga aeropuertos y vuelos

Ninguna pantalla lo hace por ti, y hay que repetirlo cada vez que se reinicia el backend:

```powershell
$hoy = Get-Date -Format yyyy-MM-dd
Invoke-RestMethod -Method Post "http://localhost:8080/api/cargarDatosDesdeArchivosVuelosAeropuerto/$hoy/14"
```

La fecha es el primer día con vuelos y el número, cuántos días más se cargan. Con estos valores puedes simular una semana desde hoy y registrar envíos a mano, que usan una fecha 7 días posterior a la actual. Para otras fechas, incluye al menos tres días después del último envío.

Volver a cargar los datos borra los envíos y vacía los almacenes.

### 3. Arranca el frontend

```powershell
cd react-frontend
npm install
npm run dev
```

Abre `http://localhost:5173`. El backend solo acepta peticiones del navegador desde esa dirección, así que el puerto 5173 debe estar libre.

## 🎮 Simular

1. En **Simulation**, añade los archivos de envíos y pulsa **Cargar**.
2. Elige el tipo y una fecha de inicio que tenga vuelos cargados y sea anterior a los envíos. Se interpreta como hora GMT, siempre que tu PC esté en la hora de Perú (UTC-5).
3. Pulsa **Simular** y, en el mapa, **Start**.

Cada segundo real equivale a **2 minutos simulados**, así que una semana dura unos 84 minutos. Los envíos se planifican cada 30 segundos. Ambos tipos de simulación se detienen con el primer envío rechazado, muestran un resumen y descargan el reporte si hay envíos planificados.

### Archivos de envíos

Cada línea es un envío:

```text
SKBO-000000001-20240617-10:00-SPIM:03
```

| `SKBO` | `000000001` | `20240617` | `10:00` | `SPIM` | `03` |
|---|---|---|---|---|---|
| Origen (Bogotá) | Número de envío | Fecha | Hora local | Destino (Lima) | Paquetes |

> [!TIP]
> Usa solo códigos de [la lista de 30 aeropuertos](springboot-backend/src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt): uno desconocido hace fallar la importación del archivo completo. Por eso ningún archivo de envíos de la carpeta `data` se puede importar tal cual: todos incluyen aeropuertos que ya no están en la lista. Crea el tuyo con este formato.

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
    algorithm/aco/    Planificador en uso
    algorithm/        Otros algoritmos, sin usar: A*, genético y recocido simulado
    controller/       Endpoints de la API
    data/             Aeropuertos, planes de vuelo y envíos
react-frontend/       Interfaz web
  src/Pages/          Pantallas
  src/Api/            Llamadas al backend
docs/img/             Imágenes de este README
```

<details>
<summary><b>⚠️ Limitaciones conocidas</b></summary>

- No hay inicio de sesión: el botón entra directamente.
- La búsqueda por número de rastreo y los dashboards no están implementados.
- Las fechas de la interfaz solo cuadran si el PC está en la hora de Perú (UTC-5).
- Las pantallas de envíos y operaciones usan una fecha adelantada 7 días.
- Al borrar la fecha de la simulación para escribir otra, el campo da un error. Usa el calendario.
- Al cargar archivos de envíos no aparece ninguna confirmación ni error en pantalla.
- Las peticiones que modifican datos se atienden de una en una. Si una espera más de un minuto, recibe un error 503.
- Dos envíos importados en archivos distintos pueden recibir el mismo número de rastreo.
- `POST /pruebas/simularColapso` no tiene condición de parada: sigue hasta que se reinicia el servidor. La interfaz no lo usa.
- `GET /vuelos/listarVuelosDTO` y `GET /envios/listarDetalleEnvioDTO/{id}` devuelven un error 500.

</details>

## 👥 Equipo

Nació en 2024 como proyecto de equipo en la Pontificia Universidad Católica del Perú (PUCP). El historial de Git conserva los commits de todos sus autores; los que solo estaban en ramas antiguas se guardan en las etiquetas `archivo/*`:

**[gabo52](https://github.com/gabo52)** · **[AVTong](https://github.com/AVTong)** · **[isaiBr](https://github.com/isaiBr)** · **[RanulfoMurillo](https://github.com/RanulfoMurillo)** · **[GerardoMurillo](https://github.com/GerardoMurillo)**

Este repositorio es una copia del original para seguir mejorándolo.
