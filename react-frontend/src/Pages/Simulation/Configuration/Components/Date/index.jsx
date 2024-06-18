import React, { useContext, useEffect, useState } from 'react'
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { DatePicker } from '@mui/x-date-pickers/DatePicker';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import './index.css'
import { userContext } from '@context/userContext/userContext';
import dayjs from 'dayjs';

function index() {
  const [selectedDate, setSelectedDate] = useState(dayjs());

  const {fechaInicialSimulacion, setFechaInicialSimulacion} = useContext(userContext);

  useEffect(()=>{
    console.log(fechaInicialSimulacion)
  },[fechaInicialSimulacion])

  const handleDateChange = (date) => {
    const jsDate = date.toDate();  // Convertir a objeto Date de JavaScript
    setFechaInicialSimulacion(jsDate);
    setSelectedDate(date);
  };

  return (
    <div className='main-date'>
      <label>Fecha origen: </label>
      <LocalizationProvider dateAdapter={AdapterDayjs}>
        <DatePicker value={selectedDate}
          onChange={handleDateChange}
          renderInput={(params) => <TextField {...params} />} />
      </LocalizationProvider>
    </div>
  )
}

export {index}