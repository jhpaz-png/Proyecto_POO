package duocuc.cl.ruta_limpia.dao;

import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.OrdenLimpieza;

import java.util.List;


public interface OrdenLimpiezaDAO {


    List<OrdenLimpieza> obtenerTodos() throws PersistenciaException;


    void insertar(OrdenLimpieza orden) throws PersistenciaException;


    void actualizar(OrdenLimpieza orden) throws PersistenciaException;


    void eliminar(String codigo) throws PersistenciaException;
}