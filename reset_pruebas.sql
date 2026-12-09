-- =====================================================================
-- TP Integrador Final - Sistema de Prestamo de Herramientas
--
-- ARCHIVO DESTRUCTIVO - SOLO PARA ENTORNO DE PRUEBAS
--
-- Borra TODAS las tablas y la vista del proyecto, junto con sus datos.
-- No borra la base de datos, pero si todo su contenido.
--
-- Este archivo NO forma parte de la instalacion. No ejecutarlo sobre una
-- base con informacion que deba conservarse.
--
-- Uso (dos pasos, en este orden):
--   1) mysql -u root -p < reset_pruebas.sql
--   2) mysql -u root -p < database.sql
--
-- Desde phpMyAdmin:
--   1) Importar reset_pruebas.sql
--   2) Importar database.sql
--
-- El segundo paso vuelve a crear la estructura y los datos de prueba.
-- =====================================================================

USE prestamos_herramientas;

SET FOREIGN_KEY_CHECKS = 0;

DROP VIEW  IF EXISTS v_stock;
DROP TABLE IF EXISTS detalle_prestamo;
DROP TABLE IF EXISTS prestamo;
DROP TABLE IF EXISTS herramienta;
DROP TABLE IF EXISTS categoria;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS empleado;
DROP TABLE IF EXISTS rol;

SET FOREIGN_KEY_CHECKS = 1;

-- Falta el paso 2: ejecutar database.sql para recrear la estructura
-- y los datos de prueba.
