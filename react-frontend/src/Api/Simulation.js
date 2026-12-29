import { axiosClient } from "./axiosClient";

export const axiosPostSimulation = (body) => axiosClient.post(`/simulacion`, body);
