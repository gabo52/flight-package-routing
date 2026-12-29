import { axiosClient } from "./axiosClient";

export const axiosGetResumen = () => axiosClient.get(`/estadisticas/resumen`);

// Fechas "2024-06-17" en GMT, incluidas; vacías dejan el periodo abierto
export const axiosGetEstadisticas = (desde, hasta) =>
  axiosClient.get(`/estadisticas`, { params: { desde: desde || undefined, hasta: hasta || undefined } });

export const axiosPostCargarVuelos = (dia, numeroDias) =>
  axiosClient.post(`/cargarDatosDesdeArchivosVuelosAeropuerto/${dia}/${numeroDias}`);
