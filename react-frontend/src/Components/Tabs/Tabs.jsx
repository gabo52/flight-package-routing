// Tabs.jsx
import React, { useState, Children, cloneElement } from "react";
import "./Tabs.css";
function Tabs({ children }) {
  const [activeIndex, setActiveIndex] = useState(0);

  return (
    <div className="content-tab-panel">
      <div className="tab-list">
        {Children.map(children, (child, index) =>
          cloneElement(child, {
            isActive: index === activeIndex,
            onActivate: () => setActiveIndex(index),
          })
        )}
      </div>
      <div className="tab-panel">{children[activeIndex].props.children}</div>
    </div>
  );
}

export default Tabs;
