import React, { useState } from 'react'
import './index.css'
import Radio from '@mui/material/Radio';
import RadioGroup from '@mui/material/RadioGroup';
import FormControlLabel from '@mui/material/FormControlLabel';
import FormControl from '@mui/material/FormControl';
import FormLabel from '@mui/material/FormLabel';

function index() {
  const [value, setValue] = useState('opcion1');

  const handleChange = (event) => {
    setValue(event.target.value);
  };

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
        <FormControlLabel value="opcion2" control={<Radio />} label="Hasta el colapso" />
      </RadioGroup>
    </div>
  )
}

export {index}