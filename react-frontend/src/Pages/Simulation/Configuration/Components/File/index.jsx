import React, { useContext, useRef } from 'react'
import './index.css'
import Add from '@assets/Icons/mas_white.png'
import { userContext } from '@context/userContext/userContext';
import Close from '@assets/Icons/close.png'

function index() {

  const fileInputRef = useRef(null);

  const {files, setFiles} = useContext(userContext);

  const handleButtonClick = () => {
    fileInputRef.current.click();
  };

  const handleFileChange = (event) => {
    const newFiles = Array.from(event.target.files);
    setFiles((prevFiles) => [...prevFiles, ...newFiles]);
  };

  const handleRemoveFile = (index) => {
    setFiles((prevFiles) => prevFiles.filter((_, i) => i !== index));
  };

  return (
    <div className='main-file'>
      <span>{`Cantidad total archivos: ${files.length}`}</span>
      <div className='section-documents'>
        <input 
          type='file' 
          accept='.txt' 
          className='load-file' 
          ref={fileInputRef}
          onChange={handleFileChange}
          multiple/>
        <div className='block-btn'>
          <button type='button' className='btn-add' onClick={handleButtonClick}>
            <img className='logo-add' src={Add}/>
          </button>
        </div>
        <div className='list-documents'>
          {files.map((file, index) => (
            <div key={index} className="file-item">
              <span className="file-name">{file.name}</span>
              <button type='button' onClick={() => handleRemoveFile(index)} className="rm">
                <img className='close-logo' src={Close}/>
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}

export {index}