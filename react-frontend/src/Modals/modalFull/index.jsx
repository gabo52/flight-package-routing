import React from 'react'
import { createPortal } from 'react-dom'
import './index.css'

function index({children}) {
  return createPortal(
    <div className='main-modal-fullBg'>
      {children}
    </div>,
    document.getElementById('modal')
  )
}

export {index}