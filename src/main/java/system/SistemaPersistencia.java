package main.java.system;

import main.java.model.VideoJuego;
import main.java.exception.ExcepcionDePersistencia;
import java.util.List;

/**
 * Define el contrato público para cualquier sistema de persistencia de
 * videojuegos.
 * Separa la interfaz de la implementación, permitiendo cambiar el modo de
 * guardado
 * (secuencial, aleatorio, base de datos) sin alterar el resto de la aplicación.
 * Cada implementación concreta debe proporcionar su propia lógica para los
 * métodos abstractos definidos aquí.
 */
public abstract class SistemaPersistencia {

    public abstract void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia;

    public abstract void actualizarVideoJuego(String idUsuario, VideoJuego actualizarJuego)
            throws ExcepcionDePersistencia;

    public abstract void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia;

    public abstract List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia;

    public abstract VideoJuego cargarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia;

    public abstract void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;

    public abstract void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;

    public abstract void creacionCopia(String idUsuario) throws ExcepcionDePersistencia;

    // Este método parece duplicar la funcionalidad de listaCompletaVideoJuego, se
    // podría revisar su propósito.
    // Por ahora, lo mantenemos según el código original.
    public abstract List<VideoJuego> transacionVideoJuego(String idUsuario) throws ExcepcionDePersistencia;
}