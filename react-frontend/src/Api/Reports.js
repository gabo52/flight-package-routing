import { axiosReportClient } from "./axiosClientReport";

export const axiosGetReport = (hini, hfin) =>
  axiosReportClient.get(`/envios/reporte/${hini}/${hfin}`);
