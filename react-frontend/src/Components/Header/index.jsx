import React, { useContext } from 'react'
import './index.css'
import Menu from '@assets/Icons/menu.png'
import { userContext } from '@context/userContext/userContext';
import Download from '@assets/Icons/descargas.png'

function index() {

  const {headerText, showDownload,
    iniDownload, finDownload,
    downloadReport
  } = useContext(userContext);

  const handleClick = () =>{
    // console.log('ini: ', iniDownload)
    // console.log('fin: ', finDownload)
    downloadReport(iniDownload, finDownload)
  }

  return (
    <div className='main-header'>
      <div className='content'>
        <button className='minimize-navbar'>
          <img className='menu' src={Menu} alt='menu'/>
        </button>
        <h1 className='title'>{headerText}</h1>
        {showDownload && <button className='download' 
        onClick={handleClick}>Descargar reporte
          <img  className='img-dow' src={Download}/>
          </button>} 
      </div>
      <hr className='separator'/>
    </div>
  )
}

export {index}