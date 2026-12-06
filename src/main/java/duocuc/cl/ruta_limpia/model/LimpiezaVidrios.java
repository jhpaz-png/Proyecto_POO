package duocuc.cl.ruta_limpia.model;

import duocuc.cl.ruta_limpia.exception.PersistenciaException;

public class LimpiezaVidrios extends OrdenLimpieza implements Resumible {

    // Atributos propios (los 2 que pide C1)
    private int metrosCuadrados; // 1 a 500
    private String acceso;       // normal o especial

    public LimpiezaVidrios(String codigo, String descripcion, int cantidadVisitas,
                           String estado, Contratante contratante,
                           int metrosCuadrados, String acceso) {
        super(codigo, descripcion, cantidadVisitas, estado, contratante);
        setMetrosCuadrados(metrosCuadrados);
        setAcceso(acceso);
    }

    public int getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(int metrosCuadrados) {
        if (metrosCuadrados < 1 || metrosCuadrados > 500) {
            throw new PersistenciaException("Los metros cuadrados deben estar entre 1 y 500.");
        }
        this.metrosCuadrados = metrosCuadrados;
    }

    public String getAcceso() {
        return acceso;
    }

    public void setAcceso(String acceso) {
        if (acceso == null || !(acceso.equalsIgnoreCase("normal")
                || acceso.equalsIgnoreCase("especial"))) {
            throw new PersistenciaException("El acceso debe ser normal o especial.");
        }
        this.acceso = acceso.toLowerCase();
    }

    // Redefinición del método abstracto del padre (polimorfismo)
    @Override
    public double calcularValor() {
        double tarifa = acceso.equals("especial") ? 150 : 50;
        return getCantidadVisitas() * metrosCuadrados * tarifa;
    }

    // Implementación del contrato de la interfaz Resumible
    @Override
    public String obtenerResumen() {
        return "Limpieza de vidrios " + getCodigo() + ": " + getDescripcion()
                + " | " + getCantidadVisitas() + " visita(s), " + metrosCuadrados
                + " m², acceso " + acceso
                + " | Total: $" + (int) calcularValor();
    }
}