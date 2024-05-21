import L from "leaflet";
import { Marker, Popup } from "react-leaflet";
import airplane from "../../Assets/airplane.png";
const CustomMarker = ({ position }) => {
  const customIcon = L.icon({
    iconUrl: airplane, // Ruta de la imagen del icono
    iconSize: [32, 32], // Tamaño del icono
    iconAnchor: [16, 32], // Punto de anclaje del icono
  });

  return (
    <Marker position={position} icon={customIcon}>
      <Popup>Poner datos del avion en movimiento </Popup>
    </Marker>
  );
};
export default CustomMarker;
