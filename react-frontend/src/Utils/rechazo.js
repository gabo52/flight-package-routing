// Un envío se rechaza por falta de espacio (colapso) o porque ningún vuelo cargado llega a tiempo
export const explicarRechazo = (motivo) => motivo === 'SIN_VUELOS'
  ? 'No hay vuelos cargados que lleguen a tiempo.'
  : 'No queda espacio en los vuelos o almacenes que llegarían a tiempo.';
