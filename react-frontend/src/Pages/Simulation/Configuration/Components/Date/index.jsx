import React, { useContext, useState } from 'react';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { DateTimePicker } from '@mui/x-date-pickers/DateTimePicker';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import './index.css';
import { userContext } from '@context/userContext/userContext';
import dayjs from 'dayjs';
import 'dayjs/locale/es';

function index() {
  const { fechaInicialSimulacion, setFechaInicialSimulacion } = useContext(userContext);

  const [selectedDateTime, setSelectedDateTime] = useState(
    fechaInicialSimulacion ? dayjs(fechaInicialSimulacion) : null
  );

  // Mientras la fecha está vacía o a medio escribir no hay fecha de inicio
  const handleDateTimeChange = (dateTime) => {
    setSelectedDateTime(dateTime);
    setFechaInicialSimulacion(dateTime && dateTime.isValid() ? dateTime.toDate() : null);
  };

  return (
    <div className='main-date'>
      <label>Fecha y hora de origen (GMT): </label>
      <LocalizationProvider dateAdapter={AdapterDayjs} adapterLocale='es'>
        <DateTimePicker
          value={selectedDateTime}
          onChange={handleDateTimeChange}
        />
      </LocalizationProvider>
    </div>
  );
}

export { index };
