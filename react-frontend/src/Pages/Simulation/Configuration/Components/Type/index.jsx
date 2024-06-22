import React, { useContext, useEffect, useState } from 'react'
import './index.css'
import Radio from '@mui/material/Radio';
import RadioGroup from '@mui/material/RadioGroup';
import FormControlLabel from '@mui/material/FormControlLabel';
import FormControl from '@mui/material/FormControl';
import FormLabel from '@mui/material/FormLabel';
import { userContext } from '@context/userContext/userContext';

function index() {
  const [value, setValue] = useState('opcion1');

  const {tipoSimulacion, setTipoSimulacion} = useContext(userContext);

  const handleChange = (event) => {
    setTipoSimulacion(value==="opcion1"?'Colapso logístico':'Semanal');
    setValue(event.target.value);
  };

  // useEffect(()=>{
  //   console.log(tipoSimulacion);
  // },[tipoSimulacion])

  return (
    <div className='main-options'>
      <label className='label-options'>Tipo:</label>
      <RadioGroup
        aria-label="opciones"
        value={value}
        onChange={handleChange}
        row
      >
        <FormControlLabel value="opcion1" control={<Radio />} label="Semanal" />
        <FormControlLabel value="opcion2" control={<Radio />} label="Colapso logístico" />
      </RadioGroup>
    </div>
  )
}

export {index}