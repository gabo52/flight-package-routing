import React, { useContext, useEffect, useRef, useState } from 'react'
import './index.css'
import { useNavigate } from 'react-router-dom'
import { userContext } from '@context/userContext/userContext';
import { axiosGetShipments } from '@api/Shipments';
import { axiosPostShipmentPacks } from '@api/Shipments';
import { axiosGetAirports } from '@api/Airports';
import { axiosGetShipmentById } from '@api/Shipments';

function index() {
  const navigate = useNavigate();

  //Variables del context
  const { statusBar, setStatusBar, envios, setEnvios, airports, setAirports } = useContext(userContext);
  
  const [currentDateTime, setCurrentDateTime] = useState('');
  const [initialDateTime, setInitialDateTime] = useState('');

  const [formData, setFormData] = useState({
    tracking: "",
    codigo: "",
    cantPaquetes: "",
    origen: null,
    destino: null,
    currentDateTime: '',
  });

  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  // Evita volver a esta pantalla si la respuesta llega cuando ya se salió de ella
  const enPantalla = useRef(false);
  useEffect(() => {
    enPantalla.current = true;
    return () => { enPantalla.current = false; };
  }, []);

  const mensajeDeError = (error) => {
    if (!error.response) return 'No hay respuesta del servidor. Mira en Operaciones si el envío se registró antes de repetirlo.';
    if (error.response.status === 400) return 'El servidor no aceptó los datos. Revisa la cantidad.';
    if (error.response.status === 503) return 'El servidor está ocupado. Inténtalo de nuevo en un momento.';
    return 'No se pudo registrar el envío. Inténtalo de nuevo.';
  };

  const validarFormulario = () => {
    const cantidad = Number(formData.cantPaquetes);
    if (!formData.origen || !formData.destino) return 'Elige la ciudad de origen y la de destino.';
    if (formData.origen === formData.destino) return 'El origen y el destino deben ser distintos.';
    if (!Number.isInteger(cantidad) || cantidad < 1) return 'La cantidad debe ser un número entero mayor que cero.';
    return '';
  };

  const handleConfirmClick = async () => {
    const mensaje = validarFormulario();
    setError(mensaje);
    if (mensaje) return;

    const body = {
      numeroTracking: formData.tracking, 
      codigo: formData.codigo,
      numeroPaquetes: Number(formData.cantPaquetes),
      aeropuertoOrigen: { idAeropuerto: formData.origen },
      aeropuertoDestino: { idAeropuerto: formData.destino },
      horaCreacion: formData.currentDateTime,
      horaRealSalidaOrigen: formData.currentDateTime
    };

    setEnviando(true);
    let creado;
    try {
      creado = (await axiosPostShipmentPacks(body)).data;
    } catch (error) {
      console.error(error);
      setError(mensajeDeError(error));
      setEnviando(false);
      return;
    }

    if (creado.estado === 'Rechazado') {
      setError('Envío rechazado: no hay vuelos con espacio que lleguen a tiempo.');
      setEnviando(false);
      return;
    }

    try {
      const envio = await axiosGetShipmentById(creado.idEnvio);
      if (!enPantalla.current) return;
      setEnvios(envio.data);
      setStatusBar('resume');
      navigate('/user/shipments/create/resume');
    } catch (error) {
      console.error(error);
      // El envío ya existe: se vacía la cantidad para no crearlo otra vez sin querer
      setError(`El envío ${creado.numeroTracking} se registró, pero no se pudo mostrar su resumen. Lo tienes en Operaciones.`);
      setFormData((prevFormData) => ({ ...prevFormData, cantPaquetes: '' }));
      setEnviando(false);
    }
  };

  const handleCancelClick = () => {
    navigate('/user/shipments');
  };

  useEffect(() => {
    axiosGetAirports()
      .then((response) => {
        setAirports(response.data);
      })
      .catch((response) => {
        console.error(response);
      });
    
    // const now = new Date(2024, 6, 22, 6, 0, 0);
    const now = new Date();
    // now.setDate(now.getDate() + 10)
    // now.setHours(now.getHours() - 16)
    now.setDate(now.getDate() + 7);
    now.setHours(now.getHours() - 5);
    now.setMinutes(now.getMinutes() - 5);
    const formattedDateTime = now.toISOString().slice(0, 16);
    //updateDateTimeWithGMT(airports[0].horario)
    setInitialDateTime(formattedDateTime)

    setFormData((prevFormData) => ({
      ...prevFormData,
      currentDateTime: formattedDateTime,
    }));
  }, []);

  const handleInputChange = (event) => {
    const { name, value } = event.target;
    setFormData((prevFormData) => ({
      ...prevFormData,
      [name]: value,
    }));
  };

  const findAirportById = (id) => {
    return airports.find((airport) => airport.idAeropuerto == id);
  };

  useEffect(() => {
    if (formData.origen && airports) {
      const airport = findAirportById(formData.origen);
      if (airport) {
        updateDateTimeWithGMT(airport.horario);
      }
    }
  }, [formData.origen, currentDateTime]);

  const updateDateTimeWithGMT = (gmt) => {
    const initialDate = new Date(initialDateTime);
    const gmtOffset = gmt * 3600000;
    const updatedTime = new Date(initialDate.getTime() + gmtOffset);

    const year = updatedTime.getFullYear();
    const month = String(updatedTime.getMonth() + 1).padStart(2, '0');
    const day = String(updatedTime.getDate()).padStart(2, '0');
    const hours = String(updatedTime.getHours()).padStart(2, '0');
    const minutes = String(updatedTime.getMinutes()).padStart(2, '0');

    const formattedDateTime = `${year}-${month}-${day}T${hours}:${minutes}`;

    setCurrentDateTime(formattedDateTime);
    setFormData((prevFormData) => ({
      ...prevFormData,
      currentDateTime: formattedDateTime
    }));
  };

  return (
    <div className="main-data">
      <div className="info">
        <div className="block origin">
          <span className="title-box">ORIGEN</span>
          <div className="row">
            <label>Identificador:</label>
            <input name='codigo' className='read-only' value={formData.codigo?formData.codigo:''} onChange={handleInputChange} readOnly />
          </div>
          <div className="row">
            <label>Ciudad:</label>
            <select name='origen' className="combo-box" value={formData.origen?formData.origen:''} onChange={handleInputChange}>
              <option value='' disabled>Elige una ciudad</option>
              {airports.map((airport) => (
                <option key={airport.idAeropuerto} value={airport.idAeropuerto}>
                  {airport.nombre}
                </option>
              ))}
            </select>
          </div>
          <div className="row">
            <label>Fecha y hora:</label>
            <input name='fechaHora' type='datetime-local' className='read-only' value={formData.currentDateTime?formData.currentDateTime:''} onChange={handleInputChange} readOnly />
          </div>
        </div>
        <div className="block destination">
          <span className="title-box">DESTINO</span>
          <div className="row">
            <label>N Tracking:</label>
            <input name='tracking' className='read-only' 
            value={formData.tracking?formData.tracking:''} 
            onChange={handleInputChange}
            readOnly />
          </div>
          <div className="row">
            <label>Ciudad:</label>
            <select name='destino' className="combo-box" value={formData.destino?formData.destino:''} onChange={handleInputChange}>
              <option value='' disabled>Elige una ciudad</option>
              {airports.map((airport) => (
                <option key={airport.idAeropuerto} value={airport.idAeropuerto}>
                  {airport.nombre}
                </option>
              ))}
            </select>
          </div>
          <div className="row">
            <label>Cantidad:</label>
            <input name='cantPaquetes' className='quantity' value={formData.cantPaquetes} onChange={handleInputChange} />
          </div>
        </div>
      </div>
      {error && <p className='error' role='alert'>{error}</p>}
      <div className='buttons'>
        <button className='create' onClick={handleConfirmClick} disabled={enviando}>{enviando ? 'Creando...' : 'Crear'}</button>
        <button className='cancel' onClick={handleCancelClick} disabled={enviando}>Cancelar</button>
      </div>
    </div>
  );
}

export { index };
