import { formatDate } from '@utils/Date'

const MAXIMO_COLUMNAS = 31;

const sumar = (a, b) => ({
  ...a,
  planificados: a.planificados + b.planificados,
  pendientes: a.pendientes + b.pendientes,
  rechazados: a.rechazados + b.rechazados,
});

// "2024-06-17" sin hora se leería como GMT y podría cambiar de día al mostrarla
const fechaCorta = (fecha) => formatDate(`${fecha}T00:00:00`);

const lunesDe = (fecha) => {
  const dia = new Date(`${fecha}T00:00:00Z`);
  dia.setUTCDate(dia.getUTCDate() - (dia.getUTCDay() + 6) % 7);
  return dia.toISOString().slice(0, 10);
};

const agrupar = (dias, claveDe) => {
  const grupos = new Map();
  dias.forEach((dia) => {
    const clave = claveDe(dia.fecha);
    grupos.set(clave, grupos.has(clave) ? sumar(grupos.get(clave), dia) : {...dia, fecha: clave});
  });
  return [...grupos.values()];
};

/* Pasa a semanas o a meses cuando no caben columnas para todos los días */
export const agruparDias = (dias) => {
  if (dias.length <= MAXIMO_COLUMNAS) {
    return {unidad: 'día', dias: dias.map((dia) => ({
      ...dia, etiqueta: fechaCorta(dia.fecha).slice(0, 5), detalle: fechaCorta(dia.fecha)}))};
  }
  const semanas = agrupar(dias, lunesDe);
  if (semanas.length <= MAXIMO_COLUMNAS) {
    return {unidad: 'semana', dias: semanas.map((semana) => ({
      ...semana, etiqueta: fechaCorta(semana.fecha).slice(0, 5), detalle: `Semana del ${fechaCorta(semana.fecha)}`}))};
  }
  return {unidad: 'mes', dias: agrupar(dias, (fecha) => fecha.slice(0, 7)).map((mes) => {
    const nombre = `${mes.fecha.slice(5)}/${mes.fecha.slice(0, 4)}`;
    return {...mes, etiqueta: nombre, detalle: nombre};
  })};
};
