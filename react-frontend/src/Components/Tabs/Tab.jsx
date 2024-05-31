// Tab.jsx
import React from "react";
import "./Tab.css";
function Tab({ label, isActive, onActivate, children }) {
  return (
    <button className={`tab ${isActive ? "active" : ""}`} onClick={onActivate}>
      {label}
    </button>
  );
}

export default Tab;
