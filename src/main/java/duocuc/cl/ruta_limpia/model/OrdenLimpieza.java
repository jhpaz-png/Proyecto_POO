

package duocuc.cl.ruta_limpia.model;

import duocuc.cl.ruta_limpia.exception.PersistenciaException;

public abstract class OrdenLimpieza {

    private final String codigo; // final: se asigna una sola vez, es inmutable (C5)
    private String descripcion;
    private int cantidadVisitas;
    private String estado; // Pendiente, En proceso o Finalizada
    private Contratante contratante;


    protected OrdenLimpieza(String codigo, String descripcion, int cantidadVisitas,
                            String estado, Contratante contratante) {
        validarCodigo(codigo);
        this.codigo = codigo;
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        setEstado(estado);
        setContratante(contratante);
    }


    public abstract double calcularValor();



    private static void validarCodigo(String codigo) {
        if (codigo == null || !codigo.matches("LIM-\\d{4}")) {
            throw new PersistenciaException(
                    "El código debe tener el formato LIM-0000 (LIM- seguido de 4 dígitos).");
        }
    }



    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new PersistenciaException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public void setCantidadVisitas(int cantidadVisitas) {
        if (cantidadVisitas < 1 || cantidadVisitas > 100) {
            throw new PersistenciaException("La cantidad de visitas debe estar entre 1 y 100.");
        }
        this.cantidadVisitas = cantidadVisitas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !(estado.equals("Pendiente")
                || estado.equals("En proceso") || estado.equals("Finalizada"))) {
            throw new PersistenciaException(
                    "El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Contratante getContratante() {
        return contratante;
    }

    public void setContratante(Contratante contratante) {
        if (contratante == null) {
            throw new PersistenciaException("La solicitud debe tener un contratante asociado.");
        }
        this.contratante = contratante;
    }
}