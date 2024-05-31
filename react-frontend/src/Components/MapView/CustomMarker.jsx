import L from "leaflet";
import { Marker, Popup } from "react-leaflet";

const CustomMarker = ({ position, popupContent, iconUrl }) => {
  const customIcon = L.icon({
    iconUrl: iconUrl, // Ruta de la imagen del icono
    iconSize: [32, 32], // Tamaño del icono
    iconAnchor: [16, 32], // Punto de anclaje del icono
  });

  return (
    <Marker position={position} icon={customIcon}>
      <Popup>{popupContent}</Popup>
    </Marker>
  );
};

export default CustomMarker;
