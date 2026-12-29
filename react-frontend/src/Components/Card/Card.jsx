import React, { useContext } from 'react';
import './Card.css';
import { useNavigate } from 'react-router-dom';
import { userContext } from '@context/userContext/userContext'

export default function Card({ titulo, descripcion, icon, goToPage, cabecera }){

  const {setTitleStatusBar, setHeaderText} = useContext(userContext)


  const navigate = useNavigate();
  const handleOnClickBtn = () =>{
    setTitleStatusBar(titulo);
    if (cabecera) setHeaderText(cabecera);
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

