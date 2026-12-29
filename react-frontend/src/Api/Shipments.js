import { axiosClient } from "./axiosClient";

export const axiosPostShipment = (body) => axiosClient.post(`/envios`, body);

export const axiosPostShipmentPacks = (body) =>
  axiosClient.post(`/envios/procesarxPaquetes`, body);

export const axiosGetPaginaEnvios = (page, size, orden, sentido) =>
  axiosClient.get(`/envios/lista`, { params: { page, size, orden, sentido } });

export const axiosGetShipmentsUntil = (hfin) =>
  axiosClient.get(`/envios/listarHastaFecha/${hfin}`);

export const axiosGetShipmentsUntilv2 = (hfin, page, size) =>
  axiosClient.get(`/envios/listarHastaFechaV2/${hfin}`, { params: { page, size } });

export const axiosGetShipmentById = (id) => axiosClient.get(`/envios/${id}`);

export const axiosGetRastreo = (numero) =>
  axiosClient.get(`/envios/rastreo`, { params: { numero } });

export const axiosGetEntregados = (hini, hfin) =>
  axiosClient.get(`/envios/entregados/${hini}/${hfin}`);

// Responde "SIN_ESPACIO", "SIN_VUELOS" o nada, si no hubo rechazos
export const axiosGetMotivoRechazo = (hini, hfin) =>
  axiosClient.get(`/envios/motivoRechazo/${hini}/${hfin}`);

export const axiosProcessShipmentsUntil = (body) =>
  axiosClient.post(`/envios/procesarHastaHora`, body);

export const axiosProcessShipmentsUntilV2 = (horaIni, horaFin) =>
  axiosClient.post(`/envios/procesarDesdeHoraV2?horaIni=${horaIni}&horaFin=${horaFin}`, {});
