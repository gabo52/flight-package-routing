import React from 'react';
import './Card.css';
import { useNavigate } from 'react-router-dom';

export default function Card({ titulo, descripcion, icon, goToPage }){

  const navigate = useNavigate();
  const handleOnClickBtn = () =>{
    navigate(goToPage);
  }

  return(
    <button className='card' onClick={handleOnClickBtn}>
      <div className='card-header'/>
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
    </button>
  );
}

