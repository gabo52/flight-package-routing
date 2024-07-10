import { axiosClient } from "./axiosClient";

export const axiosGetAirports = () => {
  axiosClient.interceptors.request.use(
    async (config) => {
      config.headers = {
        Accept: "application/json",
        "Content-Type": "application/json",
      };
      return config;
    },
    (error) => {
      Promise.reject(error);
    }
  );
  return axiosClient.get(`/aeropuertos`);
};

export const axiosGetCapacityAirports = (hini) => {
  axiosClient.interceptors.request.use(
    async (config) => {
      config.headers = {
        Accept: "application/json",
        "Content-Type": "application/json",
      };
      return config;
    },
    (error) => {
      Promise.reject(error);
    }
  );
  return axiosClient.get(`/aeropuertos/capacidades/${hini}`);
};
export const axiosGetCapacityAirportsV2 = (hini) => {
  axiosClient.interceptors.request.use(
    async (config) => {
      config.headers = {
        Accept: "application/json",
        "Content-Type": "application/json",
      };
      return config;
    },
    (error) => {
      Promise.reject(error);
    }
  );
  return axiosClient.get(`/aeropuertos/capacidadesV2/${hini}`);
};
export const axiosGetCapacityAirportsV3 = (hini, page, size) => {
  axiosClient.interceptors.request.use(
    async (config) => {
      config.headers = {
        Accept: "application/json",
        "Content-Type": "application/json",
      };
      return config;
    },
    (error) => {
      Promise.reject(error);
    }
  );
  return axiosClient.get(`/aeropuertos/capacidadesPag/${hini}`,
    {
      params: {page, size}
    }
  );
};
