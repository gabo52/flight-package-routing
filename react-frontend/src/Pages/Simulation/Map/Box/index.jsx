import React from 'react'
import './index.css'

function index({children}) {
  return (
    <div className='main-box'>
        {children}
    </div>
  )
}

export {index}