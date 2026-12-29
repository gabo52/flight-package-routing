import React, { useContext, useEffect, useState } from 'react'
import './index.css'

import Grafico from '@components/Graficos/Grafico'
import ColumnasApiladas from '@components/Graficos/ColumnasApiladas'
import BarrasHorizontales from '@components/Graficos/BarrasHorizontales'
import Cifra from '@components/Cifra/Cifra'
import { axiosGetEstadisticas } from '@api/Statistics'
import { userContext } from '@context/userContext/userContext'
import { formatDate, formatDuration, extractTime } from '@utils/Date'
import { agruparDias } from './agruparDias'

const ESTADOS = [
  {clave: 'planificados', nombre: 'Planificados', color: '#257de0'},
  {clave: 'pendientes', nombre: 'Pendientes', color: '#f2a600'},
  {clave: 'rechazados', nombre: 'Rechazados', color: '#dc3c3d'},
];

const contar = (cantidad, uno, varios) => `${cantidad.toLocaleString('es')} ${cantidad === 1 ? uno : varios}`;

const porcentaje = (parte, todo) => Math.round(parte / todo * 100);

function index() {
  const {setHeaderText, setShowDownload} = useContext(userContext);
  const [periodo, setPeriodo] = useState({desde: '', hasta: ''});
  const [datos, setDatos] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setHeaderText('Reportes');
    setShowDownload(false);
  }, []);

  const alReves = periodo.desde && periodo.hasta && periodo.hasta < periodo.desde;

  useEffect(() => {
    if (alReves) return;
    let vigente = true;
    setCargando(true);
    axiosGetEstadisticas(periodo.desde, periodo.hasta)
      .then((respuesta) => {
        if (!vigente) return;
        setDatos(respuesta.data);
        setError('');
      })
      .catch((err) => {
        if (!vigente) return;
        console.error(err);
        setDatos(null);
        setError('No se pudieron consultar los datos. Comprueba que el servidor esté en marcha.');
      })
      .finally(() => vigente && setCargando(false));
    // Si el periodo cambia antes de la respuesta, esa respuesta ya no vale
    return () => { vigente = false };
  }, [periodo.desde, periodo.hasta]);

  const handlePeriodo = (event) => setPeriodo({...periodo, [event.target.name]: event.target.value});

  return (
    <div className='panel'>
      <div className='filtros'>
        <label>Desde <input type='date' name='desde' value={periodo.desde} max={periodo.hasta} onChange={handlePeriodo}/></label>
        <label>Hasta <input type='date' name='hasta' value={periodo.hasta} min={periodo.desde} onChange={handlePeriodo}/></label>
        <button onClick={() => setPeriodo({desde: '', hasta: ''})} disabled={!periodo.desde && !periodo.hasta}>Todas las fechas</button>
        <span>Fechas en GMT</span>
      </div>
      {alReves && <p className='aviso' role='alert'>La fecha final es anterior a la inicial.</p>}
      {error && <p className='aviso' role='alert'>{error}</p>}
      {datos && <Contenido datos={datos} apagado={cargando || alReves}/>}
    </div>
  )
}

function Contenido({datos, apagado}) {
  const {dias, unidad} = agruparDias(datos.dias);
  const usados = datos.ocupacionVuelos.reduce((suma, tramo) => suma + tramo.vuelos, 0);
  const parte = (cantidad) => {
    if (datos.envios === 0) return '';
    const redondeado = porcentaje(cantidad, datos.envios);
    return `${cantidad > 0 && redondeado === 0 ? 'Menos del 1' : redondeado} % de los envíos`;
  };

  return (
    <div className={apagado ? 'apagado' : ''}>
      <div className='cifras'>
        <Cifra nombre='Envíos' valor={datos.envios} nota={contar(datos.paquetes, 'paquete', 'paquetes')}/>
        <Cifra nombre='Planificados' valor={datos.planificados} nota={parte(datos.planificados)}/>
        <Cifra nombre='Pendientes' valor={datos.pendientes} nota={parte(datos.pendientes)}/>
        <Cifra nombre='Rechazados' valor={datos.rechazados} nota={datos.rechazadosSinVuelos > 0
          ? `${contar(datos.rechazadosSinVuelos, 'es', 'son')} por falta de vuelos` : parte(datos.rechazados)}/>
        <Cifra nombre='Entrega media' valor={datos.minutosEntrega === null ? '–' : formatDuration(datos.minutosEntrega)}
          nota='Desde el registro hasta la llegada'/>
      </div>
      <div className='graficos'>
        <Grafico titulo={`Envíos por ${unidad}`} subtitulo='Según la fecha de registro'
          columnas={['Fecha', ...ESTADOS.map((estado) => estado.nombre)]}
          filas={dias.map((dia) => [dia.detalle, ...ESTADOS.map((estado) => dia[estado.clave])])}>
          <ColumnasApiladas series={ESTADOS} datos={dias}/>
        </Grafico>
        <Grafico titulo='Rutas con más envíos' subtitulo='Las 8 primeras, por número de envíos'
          columnas={['Ruta', 'Envíos', 'Paquetes']}
          filas={datos.rutas.map((ruta) => [`${ruta.origen} → ${ruta.destino}`, ruta.envios, ruta.paquetes])}>
          <BarrasHorizontales datos={datos.rutas.map((ruta) => ({
            nombre: `${ruta.origen} → ${ruta.destino}`,
            valor: ruta.envios,
            detalle: `${contar(ruta.envios, 'envío', 'envíos')}, ${contar(ruta.paquetes, 'paquete', 'paquetes')}`,
          }))}/>
        </Grafico>
        <Grafico titulo='Almacenes más llenos' subtitulo='Ocupación en su peor hora, sobre la capacidad'
          columnas={['Almacén', 'Paquetes', 'Capacidad', 'Hora (GMT)']}
          filas={datos.almacenes.map((almacen) => [almacen.nombre, almacen.paquetes, almacen.capacidad,
            `${formatDate(almacen.hora)} ${extractTime(almacen.hora)}`])}>
          <BarrasHorizontales tope={1} datos={datos.almacenes.map((almacen) => ({
            nombre: almacen.nombre,
            valor: almacen.paquetes / almacen.capacidad,
            texto: `${porcentaje(almacen.paquetes, almacen.capacidad)} %`,
            detalle: `${almacen.paquetes} de ${almacen.capacidad} paquetes, el ${formatDate(almacen.hora)} a las ${extractTime(almacen.hora)}`,
          }))}/>
        </Grafico>
        <Grafico titulo='Ocupación de los vuelos' subtitulo='Vuelos que llevan paquetes, según lo llenos que van'
          columnas={['Ocupación', 'Vuelos']}
          filas={usados === 0 ? [] : datos.ocupacionVuelos.map((tramo) => [nombreTramo(tramo), tramo.vuelos])}>
          <BarrasHorizontales datos={datos.ocupacionVuelos.map((tramo) => ({
            nombre: nombreTramo(tramo),
            valor: tramo.vuelos,
            detalle: `${contar(tramo.vuelos, 'vuelo', 'vuelos')}, el ${porcentaje(tramo.vuelos, usados)} %`,
          }))}/>
        </Grafico>
      </div>
    </div>
  )
}

const nombreTramo = ({desde, hasta}) => desde === 0 ? `Hasta el ${hasta} %` : `Más del ${desde} al ${hasta} %`;

export {index}
