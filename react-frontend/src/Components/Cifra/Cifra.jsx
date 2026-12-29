import React from 'react'
import './Cifra.css'

export default function Cifra({nombre, valor, nota}) {
  return (
    <div className='cifra'>
      <span className='nombre'>{nombre}</span>
      <strong>{typeof valor === 'number' ? valor.toLocaleString('es') : valor}</strong>
      <span className='nota'>{nota}</span>
    </div>
  )
}
