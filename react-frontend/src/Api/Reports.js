import {axiosReportClient} from './axiosClientReport';

export const axiosGetReport = (hini, hfin) =>{
    axiosReportClient.interceptors.request.use(
        async config => {
            config.headers = {
                "Accept": "application/json",
            };
            config.responseType = "blob";
            return config;
        },
        error => {
            Promise.reject(error)
    });
    return axiosReportClient.get(`/envios/reporte/${hini}/${hfin}`)
}