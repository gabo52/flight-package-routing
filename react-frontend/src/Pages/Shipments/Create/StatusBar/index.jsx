import React from 'react'
import './index.css'
import Box from '@assets/Icons/box.png'
import Resume from '@assets/Icons/recibo.png'

function index({status}) {
  return (
    <div className='main-status--bar'>
        <div className='block-status active'>
            <div className='circle'>
                <img className='logo-box' src={Box} alt='logo box'/>
            </div>
            <span>Datos</span>
        </div>
        <div className={`con ${status=='create'?'':'active'}`}/>
        <div className={`block-status ${status=='create'?'':'active'}`}>
            <div className='circle'>
                <img className='logo-resume' src={Resume} alt='logo resume'/>
            </div>
            <span>Resumen</span>
        </div>
    </div>
  )
}

export {index}