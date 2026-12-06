package duocuc.cl.ruta_limpia.model;

import duocuc.cl.ruta_limpia.exception.PersistenciaException;

public class Contratante {

    private final String codigo; // formato ENT-0001, no cambia una vez creado
    private String nombre;
    private String correo;

    public Contratante(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.matches("ENT-\\d{4}")) {
            throw new PersistenciaException(
                    "El código del contratante debe tener el formato ENT-0000 (ENT- seguido de 4 dígitos).");
        }
        this.codigo = codigo;
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new PersistenciaException("El nombre del contratante no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new PersistenciaException("El correo del contratante no puede estar vacío.");
        }
        // Formato básico: texto@texto.texto, sin espacios
        if (!correo.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new PersistenciaException(
                    "El correo no tiene un formato válido (ejemplo: nombre@dominio.cl).");
        }
        this.correo = correo.trim();
    }
}