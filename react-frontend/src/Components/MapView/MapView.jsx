import React, { useEffect, useState, useMemo, useCallback } from "react";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import "leaflet.markercluster";
import "leaflet.markercluster/dist/MarkerCluster.css";
import "leaflet.markercluster/dist/MarkerCluster.Default.css";
import { MapContainer, TileLayer, useMap } from "react-leaflet";
import CustomMarker from "./CustomMarker";
import "./MapView.css";
import airplane from "../../Assets/airplane.png";
import airportImg from "../../Assets/airport.png";

const MarkerCluster = ({ markers }) => {
  const map = useMap();

  useEffect(() => {
    const markerClusterGroup = L.markerClusterGroup({
      maxClusterRadius: 50, // Ajusta el radio máximo para clústeres
      disableClusteringAtZoom: 12, // Deshabilita la agrupación en niveles de zoom altos
    });
    markers.forEach(({ position, popupContent, customIcon }) => {
      const marker = L.marker(position, { icon: customIcon }).bindPopup(
        popupContent
      );
      markerClusterGroup.addLayer(marker);
    });
    map.addLayer(markerClusterGroup);

    return () => {
      map.removeLayer(markerClusterGroup);
    };
  }, [markers, map]);

  return null;
};

const MapView = ({ trayectorias, aeropuertos }) => {
  const [positions, setPositions] = useState([]);
  const [movingMarkersPositions, setMovingMarkersPositions] = useState([]);

  useEffect(() => {
    if (trayectorias.length > 0) {
      const worker = new Worker(new URL("./worker.js", import.meta.url));
      worker.postMessage({ trayectorias });

      worker.onmessage = (event) => {
        setPositions(event.data);
      };

      return () => {
        worker.terminate();
      };
    }
  }, [trayectorias]);

  const updateMarkersPositions = useCallback(() => {
    const now = Date.now();
    const newPositions = trayectorias
      .map((trajectory, index) => {
        const { inicio, fin } = trajectory;
        const startTime = new Date(`${inicio}`).getTime();
        const endTime = new Date(`${fin}`).getTime();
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
          return positions[index][indexPosition];
        }
        return null;
      })
      .filter((position) => position !== null);

    setMovingMarkersPositions(newPositions);
  }, [positions, trayectorias]);

  useEffect(() => {
    updateMarkersPositions();
    const intervalId = setInterval(updateMarkersPositions, 10000); // Actualizar cada 10 segundos

    return () => clearInterval(intervalId);
  }, [updateMarkersPositions]);

  const initialPosition = useMemo(() => {
    if (trayectorias.length > 0) {
      const { origen } = trayectorias[0];
      const coords = aeropuertos[origen];
      if (coords) {
        return [coords.latitud, coords.longitud];
      }
    }
    return [0, 0];
  }, [trayectorias, aeropuertos]);

  const markersSet = new Set();
  const markers = useMemo(() => {
    return trayectorias.reduce((acc, trajectory) => {
      const origenCoords = [
        trajectory.latitudOrigen,
        trajectory.longitudOrigen,
      ];
      const destinoCoords = [
        trajectory.latitudDestino,
        trajectory.longitudDestino,
      ];

      const origenKey = origenCoords.toString();
      const destinoKey = destinoCoords.toString();

      if (
        !markersSet.has(origenKey) &&
        origenCoords.every((coord) => coord !== undefined)
      ) {
        markersSet.add(origenKey);
        acc.push({
          position: origenCoords,
          popupContent: `<div><strong>${trajectory.nombreOrigen}</strong><br/>${trajectory.ciudadOrigen}</div>`,
          customIcon: L.icon({
            iconUrl: airportImg, // Usar el icono del aeropuerto
            iconSize: [32, 32], // Tamaño del icono
            iconAnchor: [16, 32], // Punto de anclaje del icono
          }),
        });
      }

      if (
        !markersSet.has(destinoKey) &&
        destinoCoords.every((coord) => coord !== undefined)
      ) {
        markersSet.add(destinoKey);
        acc.push({
          position: destinoCoords,
          popupContent: `<div><strong>${trajectory.nombreDestino}</strong><br/>${trajectory.ciudadDestino}</div>`,
          customIcon: L.icon({
            iconUrl: airportImg, // Usar el icono del aeropuerto
            iconSize: [32, 32], // Tamaño del icono
            iconAnchor: [16, 32], // Punto de anclaje del icono
          }),
        });
      }

      return acc;
    }, []);
  }, [trayectorias, aeropuertos]);

  return (
    <MapContainer
      center={initialPosition}
      zoom={3}
      minZoom={3}
      maxZoom={12}
      style={{ height: "530px", width: "100%", border: "1px solid #000000" }}
    >
      <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
      <MarkerCluster markers={markers} />
      {movingMarkersPositions.map(
        (position, index) =>
          position && (
            <CustomMarker
              key={`moving-${index}`}
              position={position}
              popupContent="Avión en movimiento"
              iconUrl={airplane} // Icono para los aviones en movimiento
            />
          )
      )}
    </MapContainer>
  );
};

export default MapView;
