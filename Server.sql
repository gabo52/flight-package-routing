-- Creación de BD
USE master
GO
IF NOT EXISTS (
   SELECT name
   FROM sys.databases
   WHERE name = N'DP1_DB'
)
CREATE DATABASE [DP1_DB]
GO

-- Creación de Tablas
-- Tabla SubRuta
USE [DP1_DB]
IF OBJECT_ID('dbo.SubRuta', 'U') IS NOT NULL
    DROP TABLE dbo.SubRuta
GO
CREATE TABLE dbo.SubRuta (
    idSubRuta INT NOT NULL PRIMARY KEY,
    idaeropuertoOrigen INT,
    idaeropuertoLlegada INT,
    activo TINYINT,
    idSubrutaPadre INT,  -- Clave foránea que hace referencia a la misma tabla Subruta
    FOREIGN KEY (idSubrutaPadre) REFERENCES dbo.Subruta(idSubruta)
);
GO
-- Tabla tmp_vuelos
USE [DP1_DB]
IF OBJECT_ID('dbo.tmp_vuelos', 'U') IS NOT NULL
    DROP TABLE dbo.tmp_vuelos
GO
CREATE TABLE dbo.tmp_vuelos (
    idtmp_vuelos INT NOT NULL PRIMARY KEY,
    cori VARCHAR(10),
    cdes VARCHAR(10),
    envio FLOAT,
    fori DATETIME,
    hori DATETIME,
    qq int
);
GO
-- Tabla Aeropuerto
USE [DP1_DB]
IF OBJECT_ID('dbo.Aeropuerto', 'U') IS NOT NULL
    DROP TABLE dbo.Aeropuerto
GO
CREATE TABLE dbo.Aeropuerto (
    idAeropuerto INT NOT NULL PRIMARY KEY,
    horario VARCHAR(50),
    nombre VARCHAR(50),
    codigo VARCHAR(50),
    capacidadAlmacenTotal INT,
    capacidadAlmacenUsada INT,
    activo TINYINT
);
GO
-- Tabla Vuelo
USE [DP1_DB]
IF OBJECT_ID('dbo.Vuelo', 'U') IS NOT NULL
    DROP TABLE dbo.Vuelo
GO
CREATE TABLE dbo.Vuelo (
    idVuelo INT NOT NULL PRIMARY KEY,
    idaeropuertoOrigen INT,
    idaeropuertoLlegada INT,
    horaSalida DATETIME,
    horaLlegada DATETIME,
    capacidadCargaTotal INT,
    capacidadCargaUsada INT,
    activo TINYINT,
    FOREIGN KEY (idaeropuertoOrigen) REFERENCES dbo.Aeropuerto(idAeropuerto),  -- Relación con Aeropuerto
    FOREIGN KEY (idaeropuertoLlegada) REFERENCES dbo.Aeropuerto(idAeropuerto)  -- Relación con Aeropuerto
);
GO
-- Tabla Envio
USE [DP1_DB]
IF OBJECT_ID('dbo.Envio', 'U') IS NOT NULL
    DROP TABLE dbo.Envio
GO
CREATE TABLE dbo.Envio (
    idEnvio INT NOT NULL PRIMARY KEY,
    numeroTracking VARCHAR(50),
    codigo VARCHAR(50),
    numeroPaquetes INT,
    idaeropuertoOrigen INT,
    idaeropuertoLlegada INT,
    horaEstimadaLlegada DATETIME,
    distanciaTotal FLOAT,
    distanciaRecorrida FLOAT,
    estado VARCHAR(50),
    activo TINYINT,
    idVuelo INT,
    idSubRuta INT,
    FOREIGN KEY (idaeropuertoOrigen) REFERENCES dbo.Aeropuerto(idAeropuerto),  -- Relación con Aeropuerto
    FOREIGN KEY (idaeropuertoLlegada) REFERENCES dbo.Aeropuerto(idAeropuerto),  -- Relación con Aeropuerto
    FOREIGN KEY (idVuelo) REFERENCES dbo.Vuelo(idVuelo),  -- Relación con Vuelo
    FOREIGN KEY (idSubRuta) REFERENCES dbo.SubRuta(idSubRuta)  -- Relación con SubRuta
);
GO
-- Tabla Continente
USE [DP1_DB]
IF OBJECT_ID('dbo.Continente', 'U') IS NOT NULL
    DROP TABLE dbo.Continente
GO
CREATE TABLE dbo.Continente (
    idContinente INT NOT NULL PRIMARY KEY,
    nombre VARCHAR(50),
    activo TINYINT
);
GO
-- Tabla Pais
USE [DP1_DB]
IF OBJECT_ID('dbo.Pais', 'U') IS NOT NULL
    DROP TABLE dbo.Pais
GO
CREATE TABLE dbo.Pais (
    idPais INT NOT NULL PRIMARY KEY,
    nombre VARCHAR(50),
    activo TINYINT,
    idContinente INT,  -- Clave foránea para establecer relación con Continente
    FOREIGN KEY (idContinente) REFERENCES dbo.Continente(idContinente)  -- Relación con Continente
);
GO
-- Tabla Ciudad
USE [DP1_DB]
IF OBJECT_ID('dbo.Ciudad', 'U') IS NOT NULL
    DROP TABLE dbo.Ciudad
GO
CREATE TABLE dbo.Ciudad (
    idCiudad INT NOT NULL PRIMARY KEY,
    nombre VARCHAR(50),
    nombreCorto VARCHAR(50),
    activo TINYINT,
    idPais INT,  -- Clave foránea para establecer relación con Pais
    FOREIGN KEY (idPais) REFERENCES dbo.Pais(idPais)  -- Relación con Pais
);
GO
-- Tabla TipoUsuario
USE [DP1_DB]
IF OBJECT_ID('dbo.TipoUsuario', 'U') IS NOT NULL
    DROP TABLE dbo.TipoUsuario
GO
CREATE TABLE dbo.TipoUsuario (
    idTipoUsuario INT NOT NULL PRIMARY KEY,
    activo TINYINT
);
GO
-- Tabla Usuario
USE [DP1_DB]
IF OBJECT_ID('dbo.Usuario', 'U') IS NOT NULL
    DROP TABLE dbo.Usuario
GO
CREATE TABLE dbo.Usuario (
    idUsuario INT NOT NULL PRIMARY KEY,
    username VARCHAR(50),
    password VARCHAR(50),
    nombres VARCHAR(50),
    apellidos VARCHAR(50),
    correoElectronico VARCHAR(50),
    activo TINYINT,
    idTipoUsuario INT,  -- Clave foránea para establecer relación con TipoUsuario
    FOREIGN KEY (idTipoUsuario) REFERENCES dbo.TipoUsuario(idTipoUsuario)  -- Relación con TipoUsuario
);
GO