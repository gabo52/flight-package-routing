import {axiosClient} from './axiosClient';

export const axiosPostSimulation = (body) =>{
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
    return axiosClient.post(`/simulacion`,body)
}



