import React, { useState, useMemo } from "react";
import "./Table.css";
import left from "../../Assets/icons/navigation/left.svg";
import right from "../../Assets/icons/navigation/right.svg";
export default function Table({
  tableId,
  columns = [],
  data = [],
  pageSize = 10,
  currentPage,
  setCurrentPage,
}) {
  const totalPages = useMemo(
    () => Math.ceil(data.length / pageSize),
    [data, pageSize]
  );
  const startIndex = (currentPage - 1) * pageSize;
  const endIndex = Math.min(startIndex + pageSize, data.length);
  const currentData = useMemo(
    () => data.slice(startIndex, endIndex),
    [data, startIndex, endIndex]
  );

  return (
    <div>
      <table>
        <thead>
          <tr>
            {columns.map((column) => (
              <th key={column.key}>{column.title}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {currentData.map((row, index) => (
            <tr key={index}>
              {columns.map((column) => (
                <td key={column.key}>{row[column.key]}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
      <div className="pagination-container">
        <button
          onClick={() => setCurrentPage((prev) => prev - 1)}
          disabled={currentPage === 1}
          className="pagination-button"
        >
          <img src={left} alt="Ir a la página anterior" />
        </button>
        <span>
          {currentPage} de {totalPages}
        </span>
        <button
          onClick={() => setCurrentPage((prev) => prev + 1)}
          disabled={currentPage === totalPages}
          className="pagination-button"
        >
          <img src={right} alt="Ir a la página siguiente" />
        </button>
      </div>
    </div>
  );
}
