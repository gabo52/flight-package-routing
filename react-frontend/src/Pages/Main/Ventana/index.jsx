import React, { useEffect, useRef } from 'react'
import './index.css'

function index({titulo, onCerrar, children}) {
  const ventana = useRef(null);

  useEffect(() => { ventana.current.showModal(); }, []);

  return (
    <dialog className='ventana' ref={ventana} onClose={onCerrar} aria-label={titulo}>
      <div className='cabecera'>
        <h2>{titulo}</h2>
        <button onClick={onCerrar}>Cerrar</button>
      </div>
      {children}
    </dialog>
  )
}

export {index}
