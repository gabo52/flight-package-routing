  import "./App.css";
  import { Route, Routes } from "react-router-dom";
  import Shipments from "./pages/Shipments/Shipments";
  import Envios from "./pages/Envios/Envios";

  function App() {
    return (
      <>
        <div className="main">
          <Routes>
            {/* Ruta para el login de la aplicacion */}
            <Route path="/" element={<p>Hola esta es la página de inicio</p>} />

            {/* 
              Ruta para el login de la aplicacion 
              Falta configurar:
              - Usuarios para validar acceso a la ruta
            */}
            <Route
              path="/home"
              element={<p>Página de inicio para usuarios logueados</p>}
            />
            <Route path="/shipments" element={<Shipments />} />
            <Route path="/envios" element={<Envios />} />
            <Route
              path="/simulation"
              element={<p>Hola esta es la página de simulaciones</p>}
            />
            <Route
              path="/dashboard"
              element={<p>Hola esta es la página de dashboards</p>}
            />

            {/* Ruta para página no encontrada */}
            <Route path="/*" element={<p>404: NOT FOUND</p>} />
          </Routes>
        </div>
      </>
    );
  }

  export default App;
