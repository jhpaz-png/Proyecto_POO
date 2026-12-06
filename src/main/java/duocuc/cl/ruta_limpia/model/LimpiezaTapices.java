package duocuc.cl.ruta_limpia.model;

import duocuc.cl.ruta_limpia.exception.PersistenciaException;

public class LimpiezaTapices extends OrdenLimpieza implements Resumible {

    // Atributos propios (los 2 que pide C1)
    private String material;    // tela o cuero
    private String tratamiento; // normal o profundo

    public LimpiezaTapices(String codigo, String descripcion, int cantidadVisitas,
                           String estado, Contratante contratante,
                           String material, String tratamiento) {
        // 1) Construye la parte heredada del padre
        super(codigo, descripcion, cantidadVisitas, estado, contratante);
        // 2) Asigna y valida los atributos propios
        setMaterial(material);
        setTratamiento(tratamiento);
    }

    // Actualizacion de constructor sin estado: (el estado parte en "Pendiente" asi cumplimos con sobrecarga constructor)
    public LimpiezaTapices(String codigo, String descripcion, int cantidadVisitas,
                           Contratante contratante, String material, String tratamiento) {
        this(codigo, descripcion, cantidadVisitas, "Pendiente", contratante, material, tratamiento);
    }


    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material == null || !(material.equalsIgnoreCase("tela")
                || material.equalsIgnoreCase("cuero"))) {
            throw new PersistenciaException("El material debe ser tela o cuero.");
        }
        this.material = material.toLowerCase();
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        if (tratamiento == null || !(tratamiento.equalsIgnoreCase("normal")
                || tratamiento.equalsIgnoreCase("profundo"))) {
            throw new PersistenciaException("El tratamiento debe ser normal o profundo.");
        }
        this.tratamiento = tratamiento.toLowerCase();
    }

    // Redefinición del método abstracto del padre (polimorfismo)
    @Override
    public double calcularValor() {
        double tarifaMaterial = material.equals("cuero") ? 3500 : 2000;
        double recargo = tratamiento.equals("profundo") ? 500 : 0;
        return getCantidadVisitas() * (tarifaMaterial + recargo);
    }

    // Implementación del contrato de la interfaz Resumible
    @Override
    public String obtenerResumen() {
        return "Limpieza de tapices " + getCodigo() + ": " + getDescripcion()
                + " | " + getCantidadVisitas() + " visita(s), material " + material
                + ", tratamiento " + tratamiento
                + " | Total: $" + (int) calcularValor();
    }
}