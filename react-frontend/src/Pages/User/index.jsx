import React from 'react'
import { index as Navbar } from '@components/Navbar'
import { index as Header } from '@components/Header'
import {Outlet} from 'react-router-dom'
import './index.css'
import { UserProvider } from '@context/userContext/userContext'

function index() {
  
  return (
    <div className='main-user'>
      <UserProvider>
        <Navbar/>
        <div className='content-user'>
          <Header title='Header'/>
          <Outlet/>
        </div>
      </UserProvider>
    </div>
  )
}

export {index}