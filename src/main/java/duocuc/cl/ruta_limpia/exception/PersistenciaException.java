package duocuc.cl.ruta_limpia.exception;

// Excepción propia para errores de validación de reglas de negocio (C7).
// Extiende RuntimeException para no obligar a usar try/catch en cada constructor,
// pero se captura de forma específica en los controladores.
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}