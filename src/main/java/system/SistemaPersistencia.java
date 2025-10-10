package main.java.system;

import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;
import java.io.File;
import java.util.List;

/**
 * Define el contrato público para cualquier sistema de persistencia de
 * videojuegos.
 */
public abstract class SistemaPersistencia {

    public abstract void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia;

    public abstract void actualizarVideoJuego(String idUsuario, VideoJuego juegoActualizado)
            throws ExcepcionDePersistencia;

    public abstract void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia;

    public abstract List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia;

    public abstract VideoJuego cargarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia;

    public abstract void compactarDatos(String idUsuario) throws ExcepcionDePersistencia;

    public abstract void creacionCopia(String idUsuario) throws ExcepcionDePersistencia;

    public abstract void escribirTodosLosJuegos(String idUsuario, List<VideoJuego> juegos)
            throws ExcepcionDePersistencia;

    public abstract String analizarFichero(String idUsuario);

    public abstract List<File> obtenerFicherosDeDatos(String idUsuario);

    // --- MÉTODOS AÑADIDOS PARA CORREGIR EL ERROR ---
    /**
     * Lee TODOS los registros del fichero (activos e inactivos). Necesario para la
     * migración.
     */
    public abstract List<VideoJuego> leerTodosLosRegistros(String idUsuario) throws ExcepcionDePersistencia;

    /**
     * Importa videojuegos desde un fichero CSV.
     */
    public abstract void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;

    /**
     * Exporta los videojuegos activos a un fichero CSV.
     */
    public abstract void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;
}