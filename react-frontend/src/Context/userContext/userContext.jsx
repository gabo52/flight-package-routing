import React, { createContext, useState } from "react";

const userContext = createContext();
function UserProvider({children}) {
  const [isMini, setIsMini] = useState(false);
  return (
    <userContext.Provider
        value={{
          isMini, setIsMini
        }}
    >
        {children}
    </userContext.Provider>
  )
}

export {userContext, UserProvider}