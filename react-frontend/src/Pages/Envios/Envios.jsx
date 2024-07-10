import React, { useContext, useEffect } from "react";
import Card from "@components/Card/Card";
import './Envios.css';
import { userContext } from "@context/userContext/userContext";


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
          icon='../../src/Assets/Envios/Operaciones.png'
          goToPage = '/user/shipments/operations'
          >
        </Card>
        <Card 
          titulo='REGISTRAR ENVIO'
          descripcion='Ingresar la información de un nuevo envío de paquetes'
          icon='../../src/Assets/Envios/RegistrarEnvio.png'
          goToPage = '/user/shipments/create/data'
          >
        </Card>
        <Card 
          titulo='REGISTRO MASIVO'
          descripcion='Sube un archivo con la información de varios envíos'
          icon='../../src/Assets/Envios/RegistroMasivo.png'
          goToPage = '/user/shipments/create/import'
          >
        </Card>
        <Card 
          titulo='LISTA DE ENVIOS'
          descripcion='Visualiza todos los pedidos programados y su respectivo estado'
          icon='../../src/Assets/Envios/ListaEnvios.png'
          goToPage = '/user/shipments/operations'
          >
        </Card>
      </div>
    </div>
  );
}
