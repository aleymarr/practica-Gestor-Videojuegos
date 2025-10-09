
package main.java.exception;

public class ExcepcionDePersistencia extends Exception {

    public ExcepcionDePersistencia(String mensaje) {
        super(mensaje);
    }

    public ExcepcionDePersistencia(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}