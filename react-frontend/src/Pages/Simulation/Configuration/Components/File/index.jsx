import React from 'react'
import './index.css'

function index({handleFileChange}) {
  return (
    <input type='file' accept='.txt' onChange={handleFileChange} className='main-file'/>
  )
}

export {index}