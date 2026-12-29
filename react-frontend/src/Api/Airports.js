import { axiosClient } from "./axiosClient";

export const axiosGetAirports = () => axiosClient.get(`/aeropuertos`);

export const axiosGetCapacityAirports = (hini) =>
  axiosClient.get(`/aeropuertos/capacidades/${hini}`);

export const axiosGetCapacityAirportsV2 = (hini) =>
  axiosClient.get(`/aeropuertos/capacidadesV2/${hini}`);

export const axiosGetCapacityAirportsV3 = (hini, page, size) =>
  axiosClient.get(`/aeropuertos/capacidadesPag/${hini}`, { params: { page, size } });
