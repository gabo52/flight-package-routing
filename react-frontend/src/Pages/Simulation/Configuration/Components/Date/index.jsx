import React, { useContext, useEffect, useState } from 'react';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { DateTimePicker } from '@mui/x-date-pickers/DateTimePicker';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import TextField from '@mui/material/TextField';
import './index.css';
import { userContext } from '@context/userContext/userContext';
import dayjs from 'dayjs';

function index() {
  const [selectedDateTime, setSelectedDateTime] = useState(dayjs());

  const { fechaInicialSimulacion, setFechaInicialSimulacion } = useContext(userContext);

  useEffect(() => {
    console.log(fechaInicialSimulacion);
  }, [fechaInicialSimulacion]);

  const handleDateTimeChange = (dateTime) => {
    const jsDate = dateTime.toDate();  // Convertir a objeto Date de JavaScript
    setFechaInicialSimulacion(jsDate);
    setSelectedDateTime(dateTime);
  };

  return (
    <div className='main-date'>
      <label>Fecha y hora de origen: </label>
      <LocalizationProvider dateAdapter={AdapterDayjs}>
        <DateTimePicker
          value={selectedDateTime}
          onChange={handleDateTimeChange}
          renderInput={(params) => <TextField {...params} />}
        />
      </LocalizationProvider>
    </div>
  );
}

export { index };
