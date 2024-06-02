import React from 'react'
import './index.css'
import PointCheck from '@assets/Icons/circulo-status-check.png'

function index() {
  return (
    <div className='main-airportRoute'>
      <div className='visual-route'>
        <div className='connect-bar origin'/>
        <img className='point-status' src={PointCheck}/>
        <div className='connect-bar destination'/>
      </div>
      <div className='name-airport'></div>
    </div>
  )
}

export {index}