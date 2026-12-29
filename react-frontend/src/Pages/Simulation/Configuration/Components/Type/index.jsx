import React, { useContext } from 'react'
import './index.css'
import Radio from '@mui/material/Radio';
import RadioGroup from '@mui/material/RadioGroup';
import FormControlLabel from '@mui/material/FormControlLabel';
import FormControl from '@mui/material/FormControl';
import FormLabel from '@mui/material/FormLabel';
import { userContext } from '@context/userContext/userContext';

function index() {
  const {tipoSimulacion, setTipoSimulacion} = useContext(userContext);

  const handleChange = (event) => {
    setTipoSimulacion(event.target.value);
  };

  return (
    <div className='main-options'>
      <label className='label-options'>Tipo:</label>
      <RadioGroup
        aria-label="opciones"
        value={tipoSimulacion}
        onChange={handleChange}
        row
      >
        <FormControlLabel value="Semanal" control={<Radio />} label="Semanal" />
        <FormControlLabel value="Colapso logístico" control={<Radio />} label="Colapso logístico" />
      </RadioGroup>
    </div>
  )
}

export {index}