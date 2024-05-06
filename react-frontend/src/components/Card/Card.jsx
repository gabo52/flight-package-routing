import React from 'react';
import './Card.css';

export default function Card({ titulo, descripcion, icon }){

  return(
    <div className='card'>
      <div className='card-header'>

      </div>
      <div className='card-body'>
        <div className='card-title'>
          {titulo}
        </div>
        <div className='card-description'>
          {descripcion}
        </div>
        <div className='card-icon'>
          <img src={icon}/>
        </div>
      </div>
    </div>
  );
}

