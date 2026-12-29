// Crea un archivo de envíos al azar para las próximas 12 horas, listo para importar o simular.
// Uso, con el backend en marcha y los vuelos cargados: node scripts/crear-envios.mjs [cantidad]
import { writeFileSync } from 'node:fs';

const ARCHIVO = 'envios-ejemplo.txt';
const HORA_EN_MS = 60 * 60 * 1000;
const HORAS = 12;
const MAXIMO_PAQUETES = 20;

const cantidad = Number(process.argv[2] ?? 150);
if (!Number.isInteger(cantidad) || cantidad < 1) {
  console.error('La cantidad debe ser un número entero mayor que cero.');
  process.exit(1);
}

const aeropuertos = await fetch('http://localhost:8080/api/aeropuertos')
  .then((respuesta) => respuesta.json())
  .catch(() => []);
if (aeropuertos.length < 2) {
  console.error('No hay aeropuertos. Arranca el backend y pulsa «Cargar vuelos» en la página de inicio.');
  process.exit(1);
}

const alAzar = (maximo) => Math.floor(Math.random() * maximo);

const lineas = Array.from({ length: cantidad }, (_, i) => {
  const posicion = alAzar(aeropuertos.length);
  const origen = aeropuertos[posicion];
  const destino = aeropuertos[(posicion + 1 + alAzar(aeropuertos.length - 1)) % aeropuertos.length];
  // La hora del archivo es la local del origen
  const local = Date.now() + (Math.random() * HORAS + Number(origen.horario)) * HORA_EN_MS;
  const [fecha, hora] = new Date(local).toISOString().split('T');
  const numero = String(i + 1).padStart(9, '0');
  const paquetes = String(1 + alAzar(MAXIMO_PAQUETES)).padStart(2, '0');
  return `${origen.codigo}-${numero}-${fecha.replaceAll('-', '')}-${hora.slice(0, 5)}-${destino.codigo}:${paquetes}`;
});

writeFileSync(ARCHIVO, lineas.join('\n'));
console.log(`${ARCHIVO}: ${cantidad} envíos para las próximas ${HORAS} horas.`);
