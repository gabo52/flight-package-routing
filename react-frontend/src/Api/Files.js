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

//   const formattedHini = new Date(hini).toISOString().slice(0, 19); // Formato ISO 8601
console.log('la hora antes de mandar es: ', hini)
return axiosClient.post(`/envios/cargarVariosArchivosYProcesar?hini=${encodeURIComponent(hini)}`, body);
//   return axiosClient.post(
//     `/envios/cargarVariosArchivosYProcesar?hini=${hini}`,
//     body
//   );
  //return axiosClient.post(`/envios/cargarVariosArchivosYProcesar/${hini}`,body)
};
