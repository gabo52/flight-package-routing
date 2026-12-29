import "./App.css";
import { Route, Routes } from 'react-router-dom'
import { index as User } from '@pages/User'

import Shipments from "@pages/Shipments/Shipments";
import Envios from "@pages/Envios/Envios";

import {index as Main} from '@pages/Main';
import {index as Home} from '@pages/Home';
import {index as Dashboard} from '@pages/Dashboard';

import {index as CreateShipment} from '@pages/Shipments/Create';
import {index as DataShipment} from '@pages/Shipments/Create/Data';
import {index as ImportShipment} from '@pages/Shipments/Create/Import';
import {index as ResumeShipment} from '@pages/Shipments/Create/Resume';

import { index as SimulationMap } from '@pages/Simulation/Map'
import { index as Simulation } from '@pages/Simulation/Configuration'

  function App() {
    return (
      <div className="main">
        <Routes>
          {/* Ruta para el login de la aplicacion */}
          <Route path="/" element={<Main/>} />

          {/* 
            Ruta para el login de la aplicacion 
            Falta configurar:
            - Usuarios para validar acceso a la ruta
          */}
          <Route path='/user/' element={<User/>}>
            <Route path='home/' element={<Home/>}/>
            
            <Route path='shipments/' element={<Envios/>}/>
            <Route path='shipments/operations/' element={<Shipments/>}/>
            <Route path='shipments/create/' element={<CreateShipment/>}>
              <Route path='data/' element={<DataShipment/>}/>
              <Route path='import/' element={<ImportShipment/>}/>
              <Route path='resume/' element={<ResumeShipment/>}/>
            </Route>

            <Route path='simulation/map' element={<SimulationMap/>}/>
            <Route path='simulation/' element={<Simulation/>}/>

            <Route path='dashboard/' element={<Dashboard/>}/>
          </Route>

          {/* Ruta para página no encontrada */}
          <Route path='/*' element={<p>Esta página no existe.</p>}/>
        </Routes>
      </div>
  )
}

export default App
