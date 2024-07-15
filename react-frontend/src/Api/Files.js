import { axiosClient } from "./axiosClientFile";

export const axiosPostFiles = (body) => {
  axiosClient.interceptors.request.use(
    async (config) => {
      config.headers = {
        Accept: "application/json",
        "Content-Type": "multipart/form-data",
      };
      return config;
    },
    (error) => {
      Promise.reject(error);
    }
  );
  return axiosClient.post(`/envios/cargarVariosArchivosEnvios`, body);
};

export const axiosPostProcessFiles = (body, hini) => {
  axiosClient.interceptors.request.use(
    async (config) => {
      config.headers = {
        Accept: "application/json",
        "Content-Type": "multipart/form-data",
      };
      return config;
    },
    (error) => {
      Promise.reject(error);
    }
  );

  const formattedHini = new Date(hini).toISOString(); // Formato ISO 8601

return axiosClient.post(`/envios/cargarVariosArchivosYProcesar?hini=${encodeURIComponent(formattedHini)}`, body);
//   return axiosClient.post(
//     `/envios/cargarVariosArchivosYProcesar?hini=${hini}`,
//     body
//   );
  //return axiosClient.post(`/envios/cargarVariosArchivosYProcesar/${hini}`,body)
};
