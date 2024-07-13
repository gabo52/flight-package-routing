import {axiosClient} from './axiosClientFile';

export const axiosPostFiles = (body) =>{
    axiosClient.interceptors.request.use(
        async config => {
            config.headers = {
                "Accept": "application/json",
                "Content-Type":"multipart/form-data"
            }
            return config;
        },
        error => {
            Promise.reject(error)
    });
    return axiosClient.post(`/envios/cargarVariosArchivosEnvios`,body)
}

export const axiosPostProcessFiles = (body,hini) =>{
    axiosClient.interceptors.request.use(
        async config => {
            config.headers = {
                "Accept": "application/json",
                "Content-Type":"multipart/form-data"
            }
            return config;
        },
        error => {
            Promise.reject(error)
    });
    return axiosClient.post(`/envios/cargarVariosArchivosYProcesar/${hini}`,body)
}