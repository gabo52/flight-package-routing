import React from 'react'

// Función para formatear la fecha
const formatDate = (isoString) => {
  const date = new Date(isoString);
  const day = String(date.getDate()).padStart(2, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0'); // Los meses son 0 indexados
  const year = date.getFullYear();
  return `${day}/${month}/${year}`;
};

export {formatDate}