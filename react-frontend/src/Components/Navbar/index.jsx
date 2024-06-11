import React, { useContext } from 'react'
import { NavLink } from 'react-router-dom/dist'
import './index.css'
import Caja from '@assets/Images/caja.png'
import HomeIcon from '@assets/Icons/home.png'
import ShipmentIcon from '@assets/Icons/shipment.png'
import SimulationIcon from '@assets/Icons/simulation.png'
import DashboardIcon from '@assets/Icons/dashboard.png'
import { userContext } from '@context/userContext/userContext'


function index() {

  const {headerText, setHeaderText} = useContext(userContext);

  const handleClick = (text) =>{
    setHeaderText(text);
  }

  return (
    <div className='main-navbar mini-navbar'>
        <div className='header'>
          {/* <button className='btn-home'> */}
            <img className='logo' alt='logo redex' src={Caja}/>
          {/* </button> */}
          <h1 className='title'>RedEx</h1>
        </div>
        <hr className='separador'/>
        <div className='options-primary'>
          <NavLink className={({isActive}) => `option-link ${isActive? 'active-link':'no-active--link'}`} 
          to='/user/home' onClick={()=> handleClick('Inicio')}>
            <img className='img-home' src={HomeIcon}/>
            <h2 className='title'>Home</h2>
          </NavLink>
          <NavLink className={({isActive}) => `option-link ${isActive? 'active-link':'no-active--link'}`} 
          to='/user/shipments' onClick={()=> handleClick('Envíos')}>
            <img className='img-home' src={ShipmentIcon}/>
            <h2 className='title'>Shipments</h2>
          </NavLink>
          <NavLink className={({isActive}) => `option-link ${isActive? 'active-link':'no-active--link'}`} 
          to='/user/simulation' onClick={()=> handleClick('Simulación')}>
            <img className='img-home' src={SimulationIcon}/>
            <h2 className='title'>Simulation</h2>
          </NavLink>
          <NavLink className={({isActive}) => `option-link ${isActive? 'active-link':'no-active--link'}`} 
          to='/user/dashboard' onClick={()=> handleClick('Reportes')}>
            <img className='img-home' src={DashboardIcon}/>
            <h2 className='title'>Dashboard</h2>
          </NavLink>
        </div>
        <div className='options-secondary'></div>
        <div className='footer'></div>
    </div>
  )
}

export {index}