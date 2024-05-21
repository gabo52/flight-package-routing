import {axiosClient} from './axiosClient';

export const axiosGetAirports = () => {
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
    return axiosClient.get(`/aeropuertos`)
}