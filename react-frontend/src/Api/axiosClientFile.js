import axios from "axios";

const axiosClient = axios.create({
  //baseURL: "http://inf226-981-4d.inf.pucp.edu.pe/api",
  baseURL: "http://localhost:8080/api",
  responseType: "json",
  headers: {
    Accept: "application/json",
    "Content-Type": "multipart/form-data",
  },
});

export { axiosClient };
