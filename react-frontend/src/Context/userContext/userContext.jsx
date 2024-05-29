import React, { createContext, useState } from "react";

const userContext = createContext();
function UserProvider({children}) {
  const [isMini, setIsMini] = useState(false);
  const [statusBar, setStatusBar] = useState('create');
  const [envios, setEnvios] = useState({});
  
  return (
    <userContext.Provider
        value={{
          isMini, setIsMini,
          statusBar, setStatusBar,
          envios, setEnvios
        }}
    >
        {children}
    </userContext.Provider>
  )
}

export {userContext, UserProvider}