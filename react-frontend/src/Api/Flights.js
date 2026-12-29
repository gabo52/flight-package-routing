import { axiosClient } from "./axiosClient";

export const axiosGetFlights = () => axiosClient.get(`/vuelos`);

// Sin límites devuelve todos los vuelos con envíos; con ellos, los que están en el aire en ese periodo
export const axiosGetTrayectorias = (desde, hasta) =>
  axiosClient.get(`/envios/listarTrayectoriasXEnviosV2`, { params: { desde, hasta } });
