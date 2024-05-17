import React, { useEffect, useState } from "react";
import "leaflet/dist/leaflet.css";
import "./MapView.css";
import CustomMarker from "./CustomMarker";
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  Polyline,
} from "react-leaflet";

const MapView = ({
  longitudOrigen,
  latitudOrigen,
  longitudDestino,
  latitudDestino,
  tiempo,
}) => {
  const [positions, setPositions] = useState([]);
  const [elapsedTime, setElapsedTime] = useState(0);
  const [movingMarkerPosition, setMovingMarkerPosition] = useState([]);

  useEffect(() => {
    // Calcula las posiciones intermedias entre la ciudad origen y destino
    const intermediatePositions = [];
    const totalTime = tiempo / 1000; // Convertir milisegundos a segundos

    for (let t = 0; t <= totalTime; t++) {
      const percentage = t / totalTime;
      const lat = latitudOrigen + (latitudDestino - latitudOrigen) * percentage;
      const lng =
        longitudOrigen + (longitudDestino - longitudOrigen) * percentage;
      intermediatePositions.push([lat, lng]);
    }

    setPositions(intermediatePositions);
  }, [latitudOrigen, longitudOrigen, latitudDestino, longitudDestino, tiempo]);

  useEffect(() => {
    // Actualiza la posición del marcador móvil
    const interval = setInterval(() => {
      if (elapsedTime < tiempo) {
        setElapsedTime((prevTime) => prevTime + 100); // Incrementa el tiempo transcurrido
        const index = Math.floor(elapsedTime / (tiempo / positions.length)); // Calcula el índice de la posición intermedia
        setMovingMarkerPosition(positions[index]);
      } else {
        clearInterval(interval); // Detiene la animación cuando se alcanza el tiempo total
      }
    }, 100);

    return () => clearInterval(interval); // Limpia el intervalo cuando el componente se desmonta
  }, [positions, elapsedTime, tiempo]);

  return (
    <MapContainer
      center={[latitudOrigen, longitudOrigen]}
      zoom={3}
      style={{ height: "1000px", width: "100%" }}
    >
      <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
      <Polyline positions={positions} color="blue" />

      {/* Marcador en el punto de origen */}
      <Marker position={[latitudOrigen, longitudOrigen]}>
        <Popup>Punto de Origen</Popup>
      </Marker>

      {/* Marcador en el punto de destino */}
      <Marker position={[latitudDestino, longitudDestino]}>
        <Popup>Punto de Destino</Popup>
      </Marker>

      {/* Marcador móvil */}
      {movingMarkerPosition.length > 0 && (
        <CustomMarker position={movingMarkerPosition} />
      )}
    </MapContainer>
  );
};

export default MapView;
