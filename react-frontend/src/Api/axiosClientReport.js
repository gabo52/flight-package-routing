import axios from "axios";

const axiosReportClient = axios.create({
  baseURL: "http://localhost:8080/api",
  responseType: "blob", // Establecer responseType a 'blob' directamente
  headers: {
    Accept: "application/pdf",
    "Content-Type": "application/json",
  },
});

export {axiosReportClient}
