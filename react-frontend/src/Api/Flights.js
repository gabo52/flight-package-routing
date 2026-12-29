import { axiosClient } from "./axiosClient";

export const axiosGetFlights = () => axiosClient.get(`/vuelos`);

export const axiosGetTrayectorias = () =>
  axiosClient.get(`/envios/listarTrayectoriasXEnviosV2`);
