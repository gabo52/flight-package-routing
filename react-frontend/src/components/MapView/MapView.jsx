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

const MapView = ({ trayectorias }) => {
  const [positions, setPositions] = useState([]);
  const [movingMarkersPositions, setMovingMarkersPositions] = useState([]);

  useEffect(() => {
    const allPositions = trayectorias.map(
      ({
        latitudOrigen,
        longitudOrigen,
        latitudDestino,
        longitudDestino,
        inicio,
        fin,
      }) => {
        const intermediatePositions = [];
        const startTime = new Date(inicio).getTime();
        const endTime = new Date(fin).getTime();
        const totalTime = (endTime - startTime) / 1000; // Convertir milisegundos a segundos

        for (let t = 0; t <= totalTime; t++) {
          const percentage = t / totalTime;
          const lat =
            latitudOrigen + (latitudDestino - latitudOrigen) * percentage;
          const lng =
            longitudOrigen + (longitudDestino - longitudOrigen) * percentage;
          intermediatePositions.push([lat, lng]);
        }

        return intermediatePositions;
      }
    );

    setPositions(allPositions);
  }, [trayectorias]);

  useEffect(() => {
    const updateMarkersPositions = () => {
      const now = Date.now();
      const newPositions = trayectorias.map((trajectory, index) => {
        const { inicio, fin } = trajectory;
        const startTime = new Date(inicio).getTime();
        const endTime = new Date(fin).getTime();
        const duration = endTime - startTime;
        const elapsed = now - startTime;

        if (positions[index] && positions[index].length > 0) {
          if (elapsed >= duration) {
            return positions[index][positions[index].length - 1];
          } else if (elapsed <= 0) {
            return positions[index][0];
          }

          const progress = elapsed / duration;
          const indexPosition = Math.floor(
            progress * (positions[index].length - 1)
          );
          return positions[index][indexPosition];
        } else {
          return null;
        }
      });

      setMovingMarkersPositions(newPositions);
    };

    updateMarkersPositions();
    const intervalId = setInterval(updateMarkersPositions, 1000); // Actualizar cada segundo

    return () => clearInterval(intervalId);
  }, [positions, trayectorias]);

  return (
    <MapContainer
      center={[trayectorias[0].latitudOrigen, trayectorias[0].longitudOrigen]}
      zoom={3}
      style={{ height: "530px", width: "100%", border: "1px solid #000000" }}
    >
      <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />

      {trayectorias.map((trajectory, index) => (
        <Polyline key={index} positions={positions[index] || []} color="blue" />
      ))}

      {trayectorias.map((trajectory, index) => (
        <Marker
          key={`origin-${index}`}
          position={[trajectory.latitudOrigen, trajectory.longitudOrigen]}
        >
          <Popup>
            <div>
              <strong>{trajectory.nombreOrigen}</strong>
              <br />
              {trajectory.ciudadOrigen}
            </div>
          </Popup>
        </Marker>
      ))}

      {trayectorias.map((trajectory, index) => (
        <Marker
          key={`destination-${index}`}
          position={[trajectory.latitudDestino, trajectory.longitudDestino]}
        >
          <Popup>
            <div>
              <strong>{trajectory.nombreDestino}</strong>
              <br />
              {trajectory.ciudadDestino}
            </div>
          </Popup>
        </Marker>
      ))}

      {movingMarkersPositions.map(
        (position, index) =>
          position && (
            <CustomMarker key={`moving-${index}`} position={position} />
          )
      )}
    </MapContainer>
  );
};

export default MapView;
