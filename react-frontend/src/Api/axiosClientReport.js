import axios from "axios";

const axiosReportClient = axios.create({
  //baseURL: "http://inf226-981-4d.inf.pucp.edu.pe/api",
  baseURL: "http://localhost:8080/api",
  responseType: "blob", // Establecer responseType a 'blob' directamente
  headers: {
    Accept: "application/pdf",
    "Content-Type": "application/json",
  },
});

export { axiosReportClient };
