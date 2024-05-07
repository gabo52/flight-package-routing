  import "./App.css";
  import Shipments from "./pages/Shipments/Shipments";
  import Envios from "./pages/Envios/Envios";
  import { Route, Routes } from 'react-router-dom'
  import { index as User } from './Pages/User'
  import { index as Simulation } from '@pages/Simulation'

  function App() {
    return (
      <div className="main">
        <Routes>
          {/* Ruta para el login de la aplicacion */}
          <Route path="/" element={<p>Hola esta es la página de inicio</p>} />

          {/* Ruta para el login de la aplicacion */}
          <Route path='/' element={<p>Hola esta es la página de inicio</p>}/>

          {/* 
            Ruta para el login de la aplicacion 
            Falta configurar:
            - Usuarios para validar acceso a la ruta
          */}
          <Route path='/user/' element={<User/>}>
            <Route path='home' element={<p>Página de inicio para usuarios logueados</p>}/>
            <Route path='shipments' element={<Shipments/>}/>
            <Route path='shipments' element={<Envios/>}/>
            <Route path='simulation' element={<Simulation/>}/>
            <Route path='dashboard' element={<p>Hola esta es la página de dashboards</p>}/>
          </Route>

          {/* Ruta para página no encontrada */}
          <Route path='/*' element={<p>404: NOT FOUND</p>}/>
        </Routes>
      </div>
  )
}

export default App
