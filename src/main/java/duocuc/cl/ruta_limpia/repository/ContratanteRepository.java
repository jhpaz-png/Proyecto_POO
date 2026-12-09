package duocuc.cl.ruta_limpia.repository;

import duocuc.cl.ruta_limpia.dao.ContratanteDAO;
import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.Contratante;

import java.util.List;

public class ContratanteRepository {

    private final ContratanteDAO dao;

    public ContratanteRepository(ContratanteDAO dao) {
        this.dao = dao;
    }

    public List<Contratante> obtenerTodos() {
        return dao.obtenerTodos();
    }

    public void agregar(Contratante contratante) {
        for (Contratante c : dao.obtenerTodos()) {
            if (c.getCodigo().equals(contratante.getCodigo())) {
                throw new PersistenciaException("Ya existe un contratante con el código " + contratante.getCodigo());
            }
        }
        dao.insertar(contratante);
    }

}