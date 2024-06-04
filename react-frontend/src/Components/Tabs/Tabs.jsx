import React, { useState, useEffect, Children, cloneElement } from "react";
import "./Tabs.css";

function Tabs({ children }) {
  const [activeIndex, setActiveIndex] = useState(0);
  const tabsArray = Children.toArray(children);

  useEffect(() => {
    if (activeIndex >= tabsArray.length) {
      setActiveIndex(0); // Ajustar solo si el índice actual ya no es válido
    }
  }, [tabsArray.length, activeIndex]);  // Dependencias para ajustar cuando cambian

  return (
    <div className="content-tab-panel">
      <div className="tab-list">
        {Children.map(tabsArray, (child, index) =>
          cloneElement(child, {
            key: index,
            isActive: index === activeIndex,
            onActivate: () => setActiveIndex(index),
          })
        )}
      </div>
      <div className="tab-panel">
        {tabsArray[activeIndex] ? tabsArray[activeIndex].props.children : "No hay contenido disponible."}
      </div>
    </div>
  );
}

export default Tabs;
