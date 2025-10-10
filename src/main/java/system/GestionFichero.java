package main.java.system;

import java.io.File;
import java.util.List;
import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;

/**
 * Clase abstracta padre para implementaciones basadas en ficheros.
 */
public abstract class GestionFichero extends SistemaPersistencia {

    protected static final String DIRECTORIO_RAIZ = "data";
    protected static final String SUBDIRECTORIO_COPIAS = "backup";

    protected File obtenerRutaFicheroUsuario(String idUsuario, String nombreFichero) {
        File directorioUsuario = new File(DIRECTORIO_RAIZ, idUsuario);
        if (!directorioUsuario.exists()) {
            directorioUsuario.mkdirs();
        }
        return new File(directorioUsuario, nombreFichero);
    }

    // --- MÉTODOS AÑADIDOS PARA COHERENCIA CON LA CLASE PADRE ---
    @Override
    public abstract List<VideoJuego> leerTodosLosRegistros(String idUsuario) throws ExcepcionDePersistencia;

    @Override
    public abstract void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;

    @Override
    public abstract void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;
}