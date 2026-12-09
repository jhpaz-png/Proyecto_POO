package duocuc.cl.ruta_limpia.repository;

import duocuc.cl.ruta_limpia.dao.OrdenLimpiezaDAO;
import duocuc.cl.ruta_limpia.exception.PersistenciaException;
import duocuc.cl.ruta_limpia.model.Contratante;
import duocuc.cl.ruta_limpia.model.OrdenLimpieza;

import java.util.ArrayList;
import java.util.List;

public class OrdenLimpiezaRepository {


    private static final int MAX_POR_CONTRATANTE = 5;


    private final OrdenLimpiezaDAO dao;

    public OrdenLimpiezaRepository(OrdenLimpiezaDAO dao) {
        this.dao = dao;
    }

    public List<OrdenLimpieza> obtenerTodos() {
        return dao.obtenerTodos();
    }


    public OrdenLimpieza buscar(String codigo) {
        for (OrdenLimpieza o : dao.obtenerTodos()) {
            if (o.getCodigo().equals(codigo)) {
                return o;
            }
        }
        return null;
    }


    public List<OrdenLimpieza> buscar(Contratante contratante) {
        List<OrdenLimpieza> resultado = new ArrayList<>();
        for (OrdenLimpieza o : dao.obtenerTodos()) {
            if (o.getContratante().getCodigo().equals(contratante.getCodigo())) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public void agregar(OrdenLimpieza orden) {
        if (buscar(orden.getCodigo()) != null) {
            throw new PersistenciaException("Ya existe una solicitud con el código " + orden.getCodigo());
        }
        if (buscar(orden.getContratante()).size() >= MAX_POR_CONTRATANTE) {
            throw new PersistenciaException("El contratante " + orden.getContratante().getNombre()
                    + " ya tiene " + MAX_POR_CONTRATANTE + " solicitudes, no puede registrar más");
        }
        dao.insertar(orden);
    }

    public void actualizar(OrdenLimpieza orden) {
        OrdenLimpieza actual = buscar(orden.getCodigo());

        if (actual != null
                && !actual.getContratante().getCodigo().equals(orden.getContratante().getCodigo())
                && buscar(orden.getContratante()).size() >= MAX_POR_CONTRATANTE) {
            throw new PersistenciaException("El contratante " + orden.getContratante().getNombre()
                    + " ya tiene " + MAX_POR_CONTRATANTE + " solicitudes, no puede registrar más");
        }
        dao.actualizar(orden);
    }

    public void eliminar(String codigo) {
        dao.eliminar(codigo);
    }
}