import React, { useContext, useEffect, useState } from 'react'
import './index.css'
import Find from '@assets/Icons/lupa.png'
import Arrow from '@assets/Icons/next.png'
import { userContext } from "@context/userContext/userContext";

function index({children, info=false}) {

  const [blockedRight, setBlockedRight] = useState(false);
  const [blockedLeft, setBlockedLeft] = useState(true);

  const {searchedElement, 
    setSearchedElement} = useContext(userContext)

  useEffect(()=>{
    setSearchedElement("")
  },[])

  return (
    <div className='total-main--box'>
      <div className='bloque-input'>
        <input placeholder='Ingresa el código'
         onChange={(event)=>setSearchedElement(event.target.value)}
         value={searchedElement}/>
        <img className='lupa' src={Find}/>
      </div>
      <div className={`main-box ${info?'info':''}`}>
          {children}
      </div>
    </div>
  )
}

export {index}