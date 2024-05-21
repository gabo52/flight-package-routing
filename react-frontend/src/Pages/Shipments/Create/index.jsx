import React, { useContext } from 'react'
import './index.css'

import {index as StatusBar} from './StatusBar'
import {index as Data} from './Data'
import { Outlet } from 'react-router-dom'
import { userContext } from '@context/userContext/userContext'


function index() {
    const {statusBar, setStatusBar} = useContext(userContext);
  return (
    <div className='main-create--shipment'>
        <h1>REGISTRAR ENVIO</h1>
        <StatusBar status={statusBar}/>
        <div className='data-shipment'>
            <Outlet/>
        </div>
    </div>
  )
}

export {index}