import React, { useContext, useEffect } from "react";
import Card from "@components/Card/Card";
import './Envios.css';
import { userContext } from "@context/userContext/userContext";
import Operaciones from "@assets/Envios/Operaciones.png";
import RegistrarEnvio from "@assets/Envios/RegistrarEnvio.png";
import RegistroMasivo from "@assets/Envios/RegistroMasivo.png";
import ListaEnvios from "@assets/Envios/ListaEnvios.png";


export default function Envios() {

  const {setShowDownload} = useContext(userContext);

  useEffect(()=>{
    setShowDownload(false)
  },[])
  
  return (
    <div className='contenedor-opciones'>
      <div className='grid-container'>
        <Card 
          titulo='OPERACIONES'
          descripcion='Visualiza los envíos programados mediante un mapa'
          icon={Operaciones}
          goToPage = '/user/shipments/operations'
          >
        </Card>
        <Card 
          titulo='REGISTRAR ENVIO'
          descripcion='Ingresar la información de un nuevo envío de paquetes'
          icon={RegistrarEnvio}
          goToPage = '/user/shipments/create/data'
          >
        </Card>
        <Card 
          titulo='REGISTRO MASIVO'
          descripcion='Sube un archivo con la información de varios envíos'
          icon={RegistroMasivo}
          goToPage = '/user/shipments/create/import'
          >
        </Card>
        <Card 
          titulo='LISTA DE ENVIOS'
          descripcion='Visualiza todos los pedidos programados y su respectivo estado'
          icon={ListaEnvios}
          goToPage = '/user/shipments/operations'
          >
        </Card>
      </div>
    </div>
  );
}
