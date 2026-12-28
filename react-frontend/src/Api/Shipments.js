import { axiosClient } from "./axiosClient";

export const axiosPostShipment = (body) => {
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
  return axiosClient.post(`/envios`, body);
};

export const axiosPostShipmentPacks = (body) => {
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
  return axiosClient.post(`/envios/procesarxPaquetes`, body);
};

export const axiosGetShipments = () => {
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
  return axiosClient.get(`/envios`);
};

export const axiosGetShipmentsUntil = (hfin) => {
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
  return axiosClient.get(`/envios/listarHastaFecha/${hfin}`);
};

export const axiosGetShipmentsUntilv2 = (hfin, page, size) => {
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
  return axiosClient.get(`/envios/listarHastaFechaV2/${hfin}`,
    {
      params: {page, size}
    }
  );
};
export const axiosGetShipmentById = (id) => {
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
  return axiosClient.get(`/envios/${id}`);
};

export const axiosGetHayRechazados = (hini, hfin) =>
  axiosClient.get(`/envios/hayRechazados/${hini}/${hfin}`);

export const axiosProcessShipmentsUntil = (body) =>{
  axiosClient.interceptors.request.use(
      async config => {
          config.headers = {
              "Accept": "application/json",
              "Content-Type":"application/json"
          }
          return config;
      },
      error => {
          Promise.reject(error)
  });
  return axiosClient.post(`/envios/procesarHastaHora`,body)
}

export const axiosProcessShipmentsUntilV2 = (horaIni, horaFin) =>{
  axiosClient.interceptors.request.use(
      async config => {
          config.headers = {
              "Accept": "application/json",
              "Content-Type":"application/json"
          }
          return config;
      },
      error => {
          Promise.reject(error)
  });
  const url = `/envios/procesarDesdeHoraV2?horaIni=${horaIni}&horaFin=${horaFin}`;

  return axiosClient.post(url, {});
}
