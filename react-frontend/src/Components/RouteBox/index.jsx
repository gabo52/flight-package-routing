import React from 'react'
import './index.css'

function index({children}) {
  return (
    <div className='main-routeBox'>{children}</div>
  )
}

export {index}