import React from "react";
import "./index.css";

import YellowPoint from "@assets/Icons/point-yellow.png";
import GreenPoint from "@assets/Icons/point-green.png";
import RedPoint from "@assets/Icons/circulo-rojo.png";
import Arrow from "@assets/Icons/flecha.png";

import { formatDate, extractTime } from "@utils/Date";

function getNivelCargaIcon(capacidadTotalDisponible, capacidadTotal) {
  const porcentaje = 1 - capacidadTotalDisponible / capacidadTotal;
  if (porcentaje < 0.3) {
    return GreenPoint;
  } else if (porcentaje < 0.7) {
    return YellowPoint;
  } else {
    return RedPoint;
  }
}

function index({ vuelo }) {
  const capUsada = vuelo.capacidadTotal - vuelo.capacidadTotalDisponible;

  return (
    <div className="main-flight">
      <div className="row header">
        <img
          className="status"
          src={getNivelCargaIcon(
            vuelo.capacidadTotalDisponible,
            vuelo.capacidadTotal
          )}
          alt="nivel carga"
        />
        {/* <img className='status' src={YellowPoint} alt="nivel carga"/> */}
        <span>{`Vuelo #${vuelo.idVuelo}`}</span>
        <span className="cap">{`( ${capUsada} / ${vuelo.capacidadTotal} )`}</span>
      </div>
      <div className="row destination">
        <span className="airport from">{vuelo.nombreOrigen}</span>
        <img className="arrow" src={Arrow} alt="arrow" />
        <span className="airport to">{vuelo.nombreDestino}</span>
      </div>
      <div className="row date">
        <span>{formatDate(vuelo.inicio)}</span>
        <span>{formatDate(vuelo.fin)}</span>
      </div>
      <div className="row time">
        <span>{extractTime(vuelo.inicio)}</span>
        <span>{extractTime(vuelo.fin)}</span>
      </div>
    </div>
  );
}

export { index };
