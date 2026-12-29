import { formatDate } from '@utils/Date'

const MAXIMO_COLUMNAS = 31;
const DIA_EN_MS = 24 * 60 * 60 * 1000;

// "2024-06-17" sin hora se leería como GMT y podría cambiar de día al mostrarla
const fechaCorta = (fecha) => formatDate(`${fecha}T00:00:00`);

const sumarDias = (fecha, dias) => new Date(Date.parse(`${fecha}T00:00:00Z`) + dias * DIA_EN_MS).toISOString().slice(0, 10);

const lunesDe = (fecha) => sumarDias(fecha, -(new Date(`${fecha}T00:00:00Z`).getUTCDay() + 6) % 7);

const mesSiguiente = (mes) => {
  const [anio, numero] = mes.split('-').map(Number);
  return numero === 12 ? `${anio + 1}-01` : `${anio}-${String(numero + 1).padStart(2, '0')}`;
};

const nombreMes = (mes) => `${mes.slice(5)}/${mes.slice(0, 4)}`;

/* claveDe da el grupo de un día; siguiente, el grupo que viene después */
const UNIDADES = [
  {unidad: 'día', claveDe: (fecha) => fecha, siguiente: (fecha) => sumarDias(fecha, 1),
    etiqueta: (fecha) => fechaCorta(fecha).slice(0, 5), detalle: fechaCorta},
  {unidad: 'semana', claveDe: lunesDe, siguiente: (lunes) => sumarDias(lunes, 7),
    etiqueta: (lunes) => fechaCorta(lunes).slice(0, 5), detalle: (lunes) => `Semana del ${fechaCorta(lunes)}`},
  {unidad: 'mes', claveDe: (fecha) => fecha.slice(0, 7), siguiente: mesSiguiente, etiqueta: nombreMes, detalle: nombreMes},
];
const ANIO = {unidad: 'año', claveDe: (fecha) => fecha.slice(0, 4), etiqueta: (anio) => anio, detalle: (anio) => anio};

// Todas las claves entre la primera y la última, o null si no caben en el gráfico
const listarClaves = (dias, {claveDe, siguiente}) => {
  const ultima = claveDe(dias[dias.length - 1].fecha);
  const claves = [claveDe(dias[0].fecha)];
  while (claves[claves.length - 1] < ultima) {
    if (claves.length === MAXIMO_COLUMNAS) return null;
    claves.push(siguiente(claves[claves.length - 1]));
  }
  return claves;
};

/* Recibe solo los días con envíos, en orden. Usa la unidad más pequeña con la que caben todas las columnas,
   incluidas las vacías. Por años solo pone los que tienen envíos: puede haber una fecha muy lejana por error */
export const agruparDias = (dias) => {
  if (dias.length === 0) return {unidad: 'día', dias: []};

  let claves = null;
  const unidad = UNIDADES.find((candidata) => (claves = listarClaves(dias, candidata))) ?? ANIO;
  claves ??= [...new Set(dias.map((dia) => unidad.claveDe(dia.fecha)))];

  const grupos = new Map(claves.map((clave) => [clave, {
    etiqueta: unidad.etiqueta(clave), detalle: unidad.detalle(clave), planificados: 0, pendientes: 0, rechazados: 0}]));
  dias.forEach((dia) => {
    const grupo = grupos.get(unidad.claveDe(dia.fecha));
    grupo.planificados += dia.planificados;
    grupo.pendientes += dia.pendientes;
    grupo.rechazados += dia.rechazados;
  });
  return {unidad: unidad.unidad, dias: [...grupos.values()]};
};
