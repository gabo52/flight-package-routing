import React, { useContext, useEffect, useState } from "react";
import "./index.css";
import { index as UploadFile } from "@pages/Simulation/Configuration/Components/File";
import { userContext } from "@context/userContext/userContext";
import { useNavigate } from "react-router-dom";

import Loading from "@assets/Icons/loading.png";
import { axiosPostProcessFiles } from "@api/Files";
import { ahoraGMT } from "@utils/Date";

function index() {
  //Subida de archivos
  const { files, setFiles, setStatusBar, arrEnvios, setArrEnvios } =
    useContext(userContext);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");

  const navigate = useNavigate();

  const handleLoadFile = () => {
    if (files.length === 0) {
      setError("Añade al menos un archivo.");
      return;
    }
    setError("");
    const formData = new FormData();
    files.forEach((file) => {
      formData.append("files", file);
    });
    setIsLoading(true);

    //Llamar al servicio que carga archivos a la base de datos
    axiosPostProcessFiles(formData, ahoraGMT())
      .then((response) => {
        setArrEnvios(response.data);
        setFiles([]);
        //Falta servicio para procesar los envios
        setStatusBar("resume");
        navigate("/user/shipments/create/resume", {
          state: { from: "masivo" },
        });
      })
      .catch((error) => {
        console.error(error);
        setIsLoading(false);
        setError("No se pudieron procesar los archivos. Revisa el formato, los códigos de aeropuerto y las cantidades.");
      });
  };

  useEffect(() => {
    setStatusBar("create");
  }, []);

  return (
    <div className="main-import--data">
      <UploadFile />
      {error && <p className="error" role="alert">{error}</p>}
      <button
        onClick={handleLoadFile}
        className={`btn-sim ${isLoading ? "disabled" : ""}`}
        disabled={isLoading}
      >
        <span>Procesar</span>
        {isLoading && <img className="load" src={Loading} />}
      </button>
    </div>
  );
}

export { index };
