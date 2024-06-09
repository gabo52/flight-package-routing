import React, { useEffect, useState, useMemo, useCallback } from "react";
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
  Popup,
  Polyline,
} from "react-leaflet";
import airportGreen from "../../Assets/airport-green.svg";
import airportRed from "../../Assets/airport-red.svg";
import airportYellow from "../../Assets/airport-yellow.svg";
import airplaneGreen from "../../Assets/airplane-green.svg";
import airplaneRed from "../../Assets/airplane-red.svg";
import airplaneYellow from "../../Assets/airplane-yellow.svg";

const getAirportIcon = (capacityUse, capacityTotal) => {
  const usagePercentage = (capacityUse / capacityTotal) * 100;
  return usagePercentage < 50
    ? airportGreen
    : usagePercentage < 75
    ? airportYellow
    : airportRed;
};

const getAirplaneIcon = (capacityTotal, capacidadTotalDisponible) => {
  const availablePercentage = (capacidadTotalDisponible / capacityTotal) * 100;
  return availablePercentage > 75
    ? airplaneGreen
    : availablePercentage > 50
    ? airplaneYellow
    : airplaneRed;
};

const getAirplaneColor = (capacityTotal, capacidadTotalDisponible) => {
  const availablePercentage = (capacidadTotalDisponible / capacityTotal) * 100;
  return availablePercentage > 75
    ? "green"
    : availablePercentage > 50
    ? "yellow"
    : "red";
};

const calculateAngle = (start, end) => {
  const [lat1, lon1] = start,
    [lat2, lon2] = end;
  const dLon = lon2 - lon1;
  const y = Math.sin(dLon) * Math.cos(lat2);
  const x =
    Math.cos(lat1) * Math.sin(lat2) -
    Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);
  return (Math.atan2(y, x) * (180 / Math.PI) + 360) % 360;
};

const MarkerCluster = ({ markers }) => {
  const map = useMap();

  useEffect(() => {
    const markerClusterGroup = L.markerClusterGroup({
      maxClusterRadius: 50,
      disableClusteringAtZoom: 12,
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

const MapView = ({ trayectorias, aeropuertos, simulatedTime }) => {
  const [positions, setPositions] = useState([]);
  const [movingMarkersPositions, setMovingMarkersPositions] = useState([]);
  const [trajectoryLines, setTrajectoryLines] = useState([]);
  //console.log("Las trayectorias que lllgaron son: ", trayectorias);

  const initialPosition = useMemo(() => {
    const validAirport = aeropuertos.find(
      (airport) =>
        airport.latitud !== undefined && airport.longitud !== undefined
    );
    return validAirport
      ? [validAirport.latitud, validAirport.longitud]
      : [0, 0];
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
            iconSize: [25, 41],
            iconAnchor: [12, 41],
          }),
        })),
    [aeropuertos]
  );

  useEffect(() => {
    if (trayectorias.length > 0) {
      const worker = new Worker(new URL("./worker.js", import.meta.url));
      worker.postMessage({ trayectorias });
      worker.onmessage = (event) => setPositions(event.data);
      return () => worker.terminate();
    }
  }, [trayectorias]);
  //Actualizar cuando cambia SimulatedTime -> renderizar marcadores en movimiento
  const updateMarkersPositions = useCallback(() => {
    /*console.log(
      "Actualizando pocisiones Simulated time: ",
      simulatedTime,
      Date.now()
    );*/

    const now = simulatedTime || Date.now();
    //const fechaEspecifica = new Date(2024, 5, 6, 8, 50, 0, 0); // Año, mes (0-11), día, hora, minuto, segundo, milisegundo
    //const now = fechaEspecifica.getTime();
    /*
    const dateObject = new Date(now);
    const formattedDate = dateObject.toLocaleString("es-ES", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
      hour12: false, // Utiliza formato de 24 horas
    });

    console.log(formattedDate); */
    //console.log(now);
    const newPositions = [];
    const newTrajectoryLines = trayectorias
      .filter(
        (trajectory) =>
          trajectory.capacidadTotal !== trajectory.capacidadTotalDisponible
      )
      .map((trajectory, index) => {
        const { inicio, fin, capacidadTotal, capacidadTotalDisponible } =
          trajectory;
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
            angle: angle - 70,
            color: getAirplaneColor(capacidadTotal, capacidadTotalDisponible),
            info: {
              inicio,
              fin,
              capacidadTotal,
              capacidadTotalDisponible,
              progreso: (progress * 100).toFixed(2),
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
  }, [positions, trayectorias, simulatedTime]);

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
      style={{ height: "90vh", width: "90vw", border: "1px solid #000000" }}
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
                html: `<img src="${data.iconUrl}" style="transform: rotate(${data.angle}deg); width: 40px; height: 40px;" />`,
                iconSize: [1, 1],
                iconAnchor: [2, 2],
                className: "custom-marker",
              })}
            >
              <Popup>
                <div>
                  <strong>Vuelo en movimiento</strong>
                  <br />
                  <strong>Inicio:</strong>{" "}
                  {new Date(data.info.inicio).toLocaleString()}
                  <br />
                  <strong>Fin:</strong>{" "}
                  {new Date(data.info.fin).toLocaleString()}
                  <br />
                  <strong>Capacidad Total:</strong> {data.info.capacidadTotal}
                  <br />
                  <strong>Capacidad Disponible:</strong>{" "}
                  {data.info.capacidadTotalDisponible}
                  <br />
                  <strong>Progreso:</strong> {data.info.progreso}%
                </div>
              </Popup>
            </Marker>
          )
      )}
      {trajectoryLines.map((trajectory, index) => (
        <React.Fragment key={index}>
          <Polyline
            positions={trajectory.pastTrajectory}
            color={trajectory.color}
            weight={1}
            opacity={0.7}
          />
          <Polyline
            positions={trajectory.futureTrajectory}
            color={trajectory.color}
            dashArray="5, 10"
            weight={1}
            opacity={0.7}
          />
        </React.Fragment>
      ))}
    </MapContainer>
  );
};

export default MapView;
