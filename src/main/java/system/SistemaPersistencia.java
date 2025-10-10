package main.java.system;

import main.java.model.VideoJuego;
import main.java.exception.ExcepcionDePersistencia;
import java.util.List;

public abstract class SistemaPersistencia {

    // ... métodos existentes ...
    public abstract void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia;

    public abstract void actualizarVideoJuego(String idUsuario, VideoJuego actualizarJuego)
            throws ExcepcionDePersistencia;

    public abstract void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia;

    public abstract List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia;

    public abstract VideoJuego cargarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia;

    public abstract void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;

    public abstract void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;

    public abstract void creacionCopia(String idUsuario) throws ExcepcionDePersistencia;

    public abstract List<VideoJuego> transacionVideoJuego(String idUsuario) throws ExcepcionDePersistencia;

    /**
     * Elimina permanentemente los registros marcados como inactivos (borrado
     * lógico).
     * 
     * @param idUsuario El identificador del usuario.
     * @throws ExcepcionDePersistencia si ocurre un error durante la operación.
     */
    public abstract void compactarDatos(String idUsuario) throws ExcepcionDePersistencia;
}