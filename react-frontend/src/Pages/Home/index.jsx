import React, { useContext, useEffect, useState } from 'react'
import './index.css'

import Card from '@components/Card/Card'
import Cifra from '@components/Cifra/Cifra'
import RegistrarEnvio from '@assets/Envios/RegistrarEnvio.png'
import Operaciones from '@assets/Envios/Operaciones.png'
import Simulacion from '@assets/Icons/simulation.png'
import Reportes from '@assets/Icons/dashboard.png'
import { axiosGetResumen, axiosPostCargarVuelos } from '@api/Statistics'
import { userContext } from '@context/userContext/userContext'
import { ahoraGMT, formatDate, extractTime } from '@utils/Date'

const DIAS_DE_VUELOS = 15;
const DIA_EN_MS = 24 * 60 * 60 * 1000;

const sumarDias = (fechaGMT, dias) => new Date(Date.parse(`${fechaGMT}Z`) + dias * DIA_EN_MS).toISOString().slice(0, 19);

function index() {
  const {setHeaderText, setShowDownload} = useContext(userContext);
  const [resumen, setResumen] = useState(null);
  const [error, setError] = useState('');
  const [cargandoVuelos, setCargandoVuelos] = useState(false);

  const consultar = async () => {
    try {
      setResumen((await axiosGetResumen()).data);
      setError('');
    } catch (err) {
      console.error(err);
      setError('No se pudo consultar la operación. Comprueba que el servidor esté en marcha.');
    }
  };

  useEffect(() => {
    setHeaderText('Inicio');
    setShowDownload(false);
    consultar();
  }, []);

  const handleCargarVuelos = async () => {
    setCargandoVuelos(true);
    try {
      // Desde ayer: donde el día empieza más tarde, algunos vuelos de ayer aún no han salido
      await axiosPostCargarVuelos(sumarDias(ahoraGMT(), -1).slice(0, 10), DIAS_DE_VUELOS);
      await consultar();
    } catch (err) {
      console.error(err);
      setError('No se pudieron cargar los vuelos. Inténtalo de nuevo.');
    } finally {
      setCargandoVuelos(false);
    }
  };

  return (
    <div className='inicio'>
      {error && <p className='aviso' role='alert'>{error}</p>}
      {resumen && resumen.vuelos === 0 && (
        <div className='sin-vuelos'>
          <p>Todavía no hay vuelos. Cárgalos para poder registrar envíos y simular las próximas dos semanas.</p>
          <button onClick={handleCargarVuelos} disabled={cargandoVuelos}>
            {cargandoVuelos ? 'Cargando…' : 'Cargar vuelos'}
          </button>
        </div>
      )}
      {resumen && resumen.vuelos > 0 && resumen.ultimoVuelo < sumarDias(ahoraGMT(), 2) && (
        <div className='sin-vuelos'>
          <p>{`Los vuelos cargados terminan el ${formatDate(resumen.ultimoVuelo)}, así que los envíos nuevos pueden rechazarse. El README explica cómo cargar otras fechas; al hacerlo se borran los envíos actuales.`}</p>
        </div>
      )}
      {resumen && (
        <section>
          <h2>La operación, ahora</h2>
          <div className='cifras'>
            <Cifra nombre='Envíos en curso' valor={resumen.enCurso} nota='Registrados y sin llegar todavía'/>
            <Cifra nombre='Pendientes' valor={resumen.pendientes} nota='Sin vuelos asignados'/>
            <Cifra nombre='Rechazados' valor={resumen.rechazados} nota='Sin espacio o sin vuelos a tiempo'/>
            <Cifra nombre='Vuelos cargados' valor={resumen.vuelos}
              nota={resumen.vuelos > 0 ? `Del ${formatDate(resumen.primerVuelo)} al ${formatDate(resumen.ultimoVuelo)}` : ''}/>
          </div>
        </section>
      )}
      <section>
        <h2>¿Qué quieres hacer?</h2>
        <div className='accesos'>
          <Card titulo='REGISTRAR ENVIO' cabecera='Envíos' icon={RegistrarEnvio} goToPage='/user/shipments/create/data'
            descripcion='Ingresar la información de un nuevo envío de paquetes'/>
          <Card titulo='OPERACIONES' cabecera='Envíos' icon={Operaciones} goToPage='/user/shipments/operations'
            descripcion='Visualiza los envíos programados mediante un mapa'/>
          <Card titulo='SIMULACIÓN' cabecera='Simulación' icon={Simulacion} goToPage='/user/simulation'
            descripcion='Simula una semana o llega hasta el colapso logístico'/>
          <Card titulo='REPORTES' cabecera='Reportes' icon={Reportes} goToPage='/user/dashboard'
            descripcion='Consulta los gráficos de envíos, vuelos y almacenes'/>
        </div>
      </section>
      {resumen && resumen.ultimosEnvios.length > 0 && (
        <section>
          <h2>Últimos envíos registrados</h2>
          <table>
            <thead>
              <tr><th>N° de rastreo</th><th>Ruta</th><th>Fecha (GMT)</th><th>Paquetes</th><th>Estado</th></tr>
            </thead>
            <tbody>
              {resumen.ultimosEnvios.map((envio) => (
                <tr key={envio.numeroTracking}>
                  <td>{envio.numeroTracking}</td>
                  <td>{`${envio.origen} → ${envio.destino}`}</td>
                  <td>{`${formatDate(envio.fecha)} ${extractTime(envio.fecha)}`}</td>
                  <td>{envio.paquetes}</td>
                  <td>{envio.estado}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </div>
  )
}

export {index}
