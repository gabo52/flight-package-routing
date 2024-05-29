import React, { createContext, useState } from "react";

const userContext = createContext();
function UserProvider({children}) {
  const [isMini, setIsMini] = useState(false);
  const [statusBar, setStatusBar] = useState('create');
  const [envios, setEnvios] = useState({});
  const [airports, setAirports] = useState([]);
  
  return (
    <userContext.Provider
        value={{
          isMini, setIsMini,
          statusBar, setStatusBar,
          envios, setEnvios,
          airports, setAirports
        }}
    >
        {children}
    </userContext.Provider>
  )
}

export {userContext, UserProvider}