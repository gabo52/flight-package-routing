import React from 'react'
import './index.css'

function index({children, info=false}) {
  return (
    <div className={`main-box ${info?'info':''}`}>
        {children}
    </div>
  )
}

export {index}