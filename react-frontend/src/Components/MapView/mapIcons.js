// Nueva función para determinar el icono basado en la capacidad de uso
const getAirportIcon = (capacityUse) => {
  if (capacityUse > 75) {
    return "airport-red.svg";
  } else if (capacityUse > 50) {
    return "airport-yellow.svg";
  } else {
    return "airport-green.svg";
  }
};
