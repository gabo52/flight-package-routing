import React, {
  useContext,
  useEffect,
  useState,
  useMemo,
  useCallback,
} from "react";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import "leaflet.markercluster";
import "leaflet.markercluster/dist/MarkerCluster.css";
import "leaflet.markercluster/dist/MarkerCluster.Default.css";
import {
  MapContainer,
  TileLayer,
  useMap,
  Marker,
  Polyline,
  Tooltip,
  useMapEvents,
} from "react-leaflet";
import airportGreen from "../../Assets/airport-green.svg";
import airportRed from "../../Assets/airport-red.svg";
import airportYellow from "../../Assets/airport-yellow.svg";
import airplaneGreen from "../../Assets/vector.svg";
import airplaneRed from "../../Assets/airplane-red.svg";
import airplaneYellow from "../../Assets/airplane-yellow.svg";
import "./MapView.css";
import { userContext } from "../../Context/userContext/userContext";

const getAirportIcon = (capacityUse, capacityTotal) => {
  const usagePercentage = (capacityUse / capacityTotal) * 100;
  return usagePercentage < 30
    ? airportGreen
    : usagePercentage < 70
    ? airportYellow
    : airportRed;
};

const getAirplaneIcon = (capacityTotal, capacidadTotalDisponible) => {
  const availablePercentage =
    ((capacityTotal - capacidadTotalDisponible) / capacityTotal) * 100;
  return availablePercentage < 30
    ? airplaneGreen
    : availablePercentage < 70
    ? airplaneYellow
    : airplaneRed;
};

const getAirplaneColor = (capacityTotal, capacidadTotalDisponible) => {
  const availablePercentage =
    ((capacityTotal - capacidadTotalDisponible) / capacityTotal) * 100;
  return availablePercentage < 30
    ? "green"
    : availablePercentage < 70
    ? "yellow"
    : "red";
};

function radians(degrees) {
  return (degrees * Math.PI) / 180;
}

const calculateAngle = (start, end) => {
  const [lat1, lon1] = start;
  const [lat2, lon2] = end;

  const φ1 = (lat1 * Math.PI) / 180;
  const φ2 = (lat2 * Math.PI) / 180;
  const λ1 = (lon1 * Math.PI) / 180;
  const λ2 = (lon2 * Math.PI) / 180;

  const y = Math.sin(λ2 - λ1) * Math.cos(φ2);
  const x =
    Math.cos(φ1) * Math.sin(φ2) -
    Math.sin(φ1) * Math.cos(φ2) * Math.cos(λ2 - λ1);
  let bearing = Math.atan2(y, x);

  bearing = (bearing * 180) / Math.PI;
  bearing = (bearing + 360) % 360;

  const angle = 90 - bearing;

  return angle;
};

const MarkerCluster = ({ markers }) => {
  const map = useMap();

  useEffect(() => {
    const markerClusterGroup = L.markerClusterGroup({
      maxClusterRadius: 5,
      disableClusteringAtZoom: 5,
    });
    markers.forEach(({ position, popupContent, customIcon }) => {
      const marker = L.marker(position, { icon: customIcon }).bindPopup(
        popupContent
      );
      markerClusterGroup.addLayer(marker);
    });
    map.addLayer(markerClusterGroup);
    return () => map.removeLayer(markerClusterGroup);
  }, [markers, map]);

  return null;
};

const ToggleTrajectoriesControl = ({
  setShowTrajectories,
  showTrajectories,
}) => {
  const map = useMapEvents({
    click: () => {},
  });

  useEffect(() => {
    const control = L.control({ position: "topleft" });

    control.onAdd = () => {
      const button = L.DomUtil.create("button", "leaflet-bar");
      button.innerHTML = showTrajectories
        ? "Ocultar Trayectorias"
        : "Mostrar Trayectorias";
      button.style.backgroundColor = "white";
      button.style.border = "1px solid #ccc";
      button.style.padding = "5px";
      button.style.cursor = "pointer";

      button.onclick = () => {
        setShowTrajectories((prev) => !prev);
        button.innerHTML = !showTrajectories
          ? "Ocultar Trayectorias"
          : "Mostrar Trayectorias";
      };

      return button;
    };

    control.addTo(map);

    return () => {
      control.remove();
    };
  }, [map, setShowTrajectories, showTrajectories]);

  return null;
};

const MapView = ({ trayectorias, aeropuertos, simulatedTime }) => {
  const { searchId } = useContext(userContext); // Usar el contexto para obtener el ID de búsqueda
  const [positions, setPositions] = useState([]);
  const [movingMarkersPositions, setMovingMarkersPositions] = useState([]);
  const [trajectoryLines, setTrajectoryLines] = useState([]);
  const [showTrajectories, setShowTrajectories] = useState(true);

  const initialPosition = useMemo(() => {
    const validAirport = aeropuertos.find(
      (airport) =>
        airport.latitud !== undefined && airport.longitud !== undefined
    );
    return validAirport
      ? [validAirport.latitud, validAirport.longitud]
      : [10, -7];
  }, [aeropuertos]);

  const airportMarkers = useMemo(
    () =>
      aeropuertos
        .filter(
          (aeropuerto) =>
            aeropuerto.latitud !== undefined &&
            aeropuerto.longitud !== undefined
        )
        .map((aeropuerto) => ({
          position: [aeropuerto.latitud, aeropuerto.longitud],
          popupContent: `<div><strong>${aeropuerto.city}</strong><br/>${aeropuerto.pais}<br/><strong>Capacidad usada:</strong>${aeropuerto.capacity_use}<br/><strong>Capacidad total:</strong>${aeropuerto.capacity_total}</div>`,
          customIcon: L.icon({
            iconUrl: getAirportIcon(
              aeropuerto.capacity_use,
              aeropuerto.capacity_total
            ),
            iconSize: [17, 17],
            iconAnchor: [1, 1],
          }),
        })),
    [aeropuertos]
  );

  const filteredTrayectorias = useMemo(
    () =>
      searchId
        ? trayectorias.filter(
            (trayectoria) => trayectoria.idVuelo === parseInt(searchId)
          )
        : trayectorias,
    [trayectorias, searchId]
  );

  useEffect(() => {
    if (filteredTrayectorias.length > 0) {
      const worker = new Worker(new URL("./worker.js", import.meta.url));
      worker.postMessage({ trayectorias: filteredTrayectorias }); // Línea corregida
      worker.onmessage = (event) => setPositions(event.data);
      return () => worker.terminate();
    }
  }, [filteredTrayectorias]);

  const updateMarkersPositions = useCallback(() => {
    const newTime = new Date();
    newTime.setDate(newTime.getDate() + 7);
    newTime.setHours(newTime.getHours() - 6);
    newTime.setMinutes(newTime.getMinutes() - 20);

    // console.log('la hora es: ',newTime)

    // Usa simulatedTime si está disponible, sino usa newTime
    const now = simulatedTime ? new Date(simulatedTime) : newTime;
    // console.log('La hora referenciada es: ', now);
    const newPositions = [];
    const newTrajectoryLines = filteredTrayectorias
      .filter(
        (trajectory) =>
          trajectory.capacidadTotal !== trajectory.capacidadTotalDisponible
      )
      .map((trajectory, index) => {
        const {
          inicio,
          fin,
          capacidadTotal,
          capacidadTotalDisponible,
          idVuelo,
        } = trajectory;
        const startTime = new Date(inicio).getTime();
        const endTime = new Date(fin).getTime();
        const duration = endTime - startTime;
        const elapsed = now - startTime;

        if (
          positions[index] &&
          positions[index].length > 0 &&
          now >= startTime &&
          now <= endTime
        ) {
          const progress = elapsed / duration;
          const indexPosition = Math.floor(
            progress * (positions[index].length - 1)
          );
          const nextPositionIndex = Math.min(
            indexPosition + 1,
            positions[index].length - 1
          );
          const angle = calculateAngle(
            positions[index][indexPosition],
            positions[index][nextPositionIndex]
          );
          newPositions.push({
            position: positions[index][indexPosition],
            iconUrl: getAirplaneIcon(capacidadTotal, capacidadTotalDisponible),
            angle: angle > 0 ? 360 - angle : -angle,
            color: getAirplaneColor(capacidadTotal, capacidadTotalDisponible),
            info: {
              inicio,
              fin,
              capacidadTotal,
              capacidadTotalDisponible,
              progreso: (progress * 100).toFixed(2),
              idVuelo,
            },
          });
          return {
            pastTrajectory: positions[index].slice(0, indexPosition + 1),
            futureTrajectory: positions[index].slice(indexPosition + 1),
            color: getAirplaneColor(capacidadTotal, capacidadTotalDisponible),
          };
        }
        return null;
      })
      .filter((trajectory) => trajectory !== null);

    setMovingMarkersPositions(newPositions);
    setTrajectoryLines(newTrajectoryLines);
  }, [positions, filteredTrayectorias, simulatedTime]);

  useEffect(() => {
    updateMarkersPositions();
    const intervalId = setInterval(updateMarkersPositions, 1);
    return () => clearInterval(intervalId);
  }, [updateMarkersPositions, simulatedTime]);

  return (
    <MapContainer
      center={initialPosition}
      zoom={3}
      minZoom={3}
      maxZoom={12}
      style={{ height: "100%", width: "100%", border: "1px solid #000000" }}
    >
      <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
      <MarkerCluster markers={airportMarkers} />
      {movingMarkersPositions.map(
        (data, index) =>
          data && (
            <Marker
              key={`moving-${index}`}
              position={data.position}
              icon={L.divIcon({
                html: `<img src="${data.iconUrl}" style="transform: rotate(${data.angle}deg); width: 20px; height: 20px;" />`,
                iconSize: [1, 1],
                iconAnchor: [10, 10],
                className: "custom-marker",
              })}
            >
              <Tooltip
                direction="top"
                offset={[0, -30]}
                opacity={1}
                backgroundColor="rgba(255, 255, 0)"
                sticky
              >
                <div
                  className="tooltip-content"
                  style={{
                    backgroundColor: "rgba(255, 255, 153)",
                    fontFamily: "sans-serif",
                    fontSize: "15px",
                    lineHeight: "1.2",
                    margin: "0",
                    borderRadius: "5px",
                  }}
                >
                  <strong>Vuelo: #{data.info.idVuelo}</strong>
                  <br />
                  <strong>
                    <u>Capacidad y uso:</u>
                  </strong>
                  <br />
                  <strong>Total:</strong> {data.info.capacidadTotal}
                  <br />
                  <strong>Usado:</strong>{" "}
                  {data.info.capacidadTotal -
                    data.info.capacidadTotalDisponible}{" "}
                  (
                  {(
                    ((data.info.capacidadTotal -
                      data.info.capacidadTotalDisponible) /
                      data.info.capacidadTotal) *
                    100
                  ).toFixed(2)}
                  %)
                  <br />
                  <strong>
                    <u>Tiempos:</u>
                  </strong>
                  <br />
                  <strong>Inicio:</strong>{" "}
                  {new Date(data.info.inicio).toLocaleString()}
                  <br />
                  <strong>Fin:</strong>{" "}
                  {new Date(data.info.fin).toLocaleString()}
                  <br />
                  <strong>Tiempo restante:</strong>
                  {new Date(data.info.fin).getTime() > new Date().getTime()
                    ? new Date(
                        new Date(data.info.fin).getTime() - new Date().getTime()
                      )
                        .toISOString()
                        .substr(11, 8)
                    : "00:00:00"}
                </div>
              </Tooltip>
            </Marker>
          )
      )}
      {showTrajectories &&
        trajectoryLines.map((trajectory, index) => (
          <React.Fragment key={index}>
            <Polyline
              positions={trajectory.pastTrajectory}
              color={trajectory.color}
              dashArray="5, 5"
              weight={0.5}
              opacity={0.7}
            />
            <Polyline
              positions={trajectory.futureTrajectory}
              color={trajectory.color}
              weight={0.5}
              opacity={0.9}
            />
          </React.Fragment>
        ))}
      <ToggleTrajectoriesControl
        setShowTrajectories={setShowTrajectories}
        showTrajectories={showTrajectories}
      />
    </MapContainer>
  );
};

export default MapView;
