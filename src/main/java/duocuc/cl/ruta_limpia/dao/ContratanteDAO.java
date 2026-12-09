package duocuc.cl.ruta_limpia.dao;

import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.Contratante;

import java.util.List;

public interface ContratanteDAO {
    List<Contratante> obtenerTodos() throws PersistenciaException;
    void insertar(Contratante contratante) throws PersistenciaException;
}