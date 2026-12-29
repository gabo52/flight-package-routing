import { axiosClient } from "./axiosClientFile";

export const axiosPostFiles = (body) =>
  axiosClient.post(`/envios/cargarVariosArchivosEnvios`, body);

export const axiosPostProcessFiles = (body, hini) =>
  axiosClient.post(`/envios/cargarVariosArchivosYProcesar?hini=${encodeURIComponent(hini)}`, body);
