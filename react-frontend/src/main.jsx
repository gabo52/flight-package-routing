import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.jsx'
import './index.css'
import { BrowserRouter } from 'react-router-dom'
import { createTheme, ThemeProvider } from '@mui/material/styles'
import { esES as textos } from '@mui/material/locale'
import { esES as textosTablas } from '@mui/x-data-grid'
import { esES as textosCalendario } from '@mui/x-date-pickers/locales'

const tema = createTheme({}, textos, textosTablas, textosCalendario)

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <ThemeProvider theme={tema}>
      <BrowserRouter>
        <App />
      </BrowserRouter>
    </ThemeProvider>
  </React.StrictMode>,
)
