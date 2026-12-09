package duocuc.cl.ruta_limpia.exception;

public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    // la usamos para avisar errores, con o sin el detalle de la base de datos
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

// se agrego nueva exception para solucionar errores y mensajes