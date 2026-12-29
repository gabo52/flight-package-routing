import React from 'react'

// El servidor trabaja en GMT: hora actual en su formato, "2024-06-17T15:00:00"
const ahoraGMT = () => new Date().toISOString().slice(0, 19);

// Las horas del servidor son GMT y no lo indican. Leerlas como del PC daría errores donde hay cambio de hora
const leerGMT = (iso) => new Date(/(Z|[+-]\d\d:\d\d)$/.test(iso) ? iso : `${iso}Z`);

// Función para formatear la fecha
const formatDate = (isoString) => {
  const date = leerGMT(isoString);
  const day = String(date.getUTCDate()).padStart(2, '0');
  const month = String(date.getUTCMonth() + 1).padStart(2, '0'); // Los meses son 0 indexados
  const year = date.getUTCFullYear();
  return `${day}/${month}/${year}`;
};

const extractTime = (isoString) => {
  const date = leerGMT(isoString);
  const hours = date.getUTCHours().toString().padStart(2, '0');
  const minutes = date.getUTCMinutes().toString().padStart(2, '0');
  return `${hours}:${minutes}`;
};

const extractTimeGMT = (isoString,gmt=0) => {
  const date = leerGMT(isoString);
  const hours = date.getUTCHours().toString().padStart(2, '0');
  const minutes = date.getUTCMinutes().toString().padStart(2, '0');
  const horaNueva = (parseInt(hours,10) + parseInt(gmt,10) + 24) % 24;
  return `${horaNueva.toString().padStart(2, '0')}:${minutes}`;
};


const formatDateTime = (fechaISO) =>{
  const date = leerGMT(fechaISO);

  // Obtener partes de la fecha
  const horas = date.getUTCHours().toString().padStart(2, '0');
  const minutos = date.getUTCMinutes().toString().padStart(2, '0');
  const segundos = date.getUTCSeconds().toString().padStart(2, '0');
  const dia = date.getUTCDate().toString().padStart(2, '0');
  const mes = (date.getUTCMonth() + 1).toString().padStart(2, '0'); // Los meses van de 0 a 11 en JavaScript
  const anio = date.getUTCFullYear();

  // Formatear la fecha en el formato deseado
  const formattedFecha = `${dia}/${mes}/${anio} - ${horas}:${minutos}:${segundos}`;

  return formattedFecha;
}

const formatDateTimeGTM = (fechaISO, gmt=0) =>{
  const date = leerGMT(fechaISO);

  // Obtener partes de la fecha
  const horas = date.getUTCHours().toString().padStart(2, '0');
  const minutos = date.getUTCMinutes().toString().padStart(2, '0');
  const segundos = date.getUTCSeconds().toString().padStart(2, '0');
  const dia = date.getUTCDate().toString().padStart(2, '0');
  const mes = (date.getUTCMonth() + 1).toString().padStart(2, '0'); // Los meses van de 0 a 11 en JavaScript
  const anio = date.getUTCFullYear();

  let horaNueva = parseInt(horas,0) + parseInt(gmt,10)
  if(horaNueva<0)horaNueva = 24 + horaNueva;
  // Formatear la fecha en el formato deseado
  const formattedFecha = `${dia}/${mes}/${anio} - ${horaNueva}:${minutos}:${segundos}`;

  return formattedFecha;
}

const formatElapsedTime = (seconds) => {
  const days = Math.floor(seconds / (3600 * 24));
  const hours = Math.floor((seconds % (3600 * 24)) / 3600);
  const minutes = Math.floor((seconds % 3600) / 60);
  const secs = seconds % 60;
  return `${days.toString().padStart(2, '0')}:${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
};

// Minutos como "13 h 27 min"
const formatDuration = (minutos) => {
  const horas = Math.floor(minutos / 60);
  return horas > 0 ? `${horas} h ${minutos % 60} min` : `${minutos} min`;
};

export {ahoraGMT, formatDuration, formatDate, extractTime, formatDateTime, formatElapsedTime, extractTimeGMT, formatDateTimeGTM}