import React from 'react'
import './index.css'
import YellowPoint from '@assets/Icons/point-yellow.png'
import GreenPoint from '@assets/Icons/point-green.png'


function index() {
  return (
    <div className='main-row--airport'>
      <div className='row-airport'>
        <img src={YellowPoint}/>
        <span>Lima - Perú</span>
      </div>
      <span className='capacity'>(900/1500)</span>
    </div>
  )
}

export {index}