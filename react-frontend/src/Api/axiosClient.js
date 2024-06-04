import axios from "axios";

const axiosClient = axios.create({
  baseURL: "http://inf226-981-4d.inf.pucp.edu.pe/api",
  responseType: "json",
  headers: {
    Accept: "application/json",
    "Content-Type": "application/json",
  },
});

export { axiosClient };
