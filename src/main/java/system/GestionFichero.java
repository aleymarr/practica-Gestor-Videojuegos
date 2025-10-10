package main.java.system;

import java.io.File;
import java.util.List;
import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;

/**
 * Clase abstracta padre para implementaciones basadas en ficheros.
 * CORREGIDO: Ahora gestiona una estructura de directorios jerárquica por
 * usuario y formato.
 */
public abstract class GestionFichero extends SistemaPersistencia {

    protected static final String DIRECTORIO_RAIZ = "data";
    protected static final String SUBDIRECTORIO_COPIAS = "backup";

    /**
     * CORREGIDO: Obtiene la ruta a un fichero de datos, creando la estructura
     * de directorios 'data/idUsuario/subdirectorioFormato/' si no existe.
     *
     * @param idUsuario            El identificador del usuario.
     * @param subdirectorioFormato El subdirectorio específico del formato (ej:
     *                             "text", "binary").
     * @param nombreFichero        El nombre del archivo a gestionar.
     * @return Un objeto File apuntando al fichero de datos final.
     */
    protected File obtenerRutaFicheroUsuario(String idUsuario, String subdirectorioFormato, String nombreFichero) {
        File directorioUsuario = new File(DIRECTORIO_RAIZ, idUsuario);
        File directorioFormato = new File(directorioUsuario, subdirectorioFormato);

        // mkdirs() crea toda la ruta de directorios si no existen.
        if (!directorioFormato.exists()) {
            directorioFormato.mkdirs();
        }

        return new File(directorioFormato, nombreFichero);
    }

    /**
     * NUEVO MÉTODO: Obtiene la ruta al directorio de copias de seguridad del
     * usuario,
     * creando la estructura 'data/idUsuario/backup/' si no existe.
     *
     * @param idUsuario El identificador del usuario.
     * @return Un objeto File apuntando al directorio de copias de seguridad.
     */
    protected File obtenerRutaDirectorioBackup(String idUsuario) {
        File directorioUsuario = new File(DIRECTORIO_RAIZ, idUsuario);
        File directorioBackup = new File(directorioUsuario, SUBDIRECTORIO_COPIAS);

        if (!directorioBackup.exists()) {
            directorioBackup.mkdirs();
        }

        return directorioBackup;
    }

    // Los métodos abstractos se mantienen igual.
    @Override
    public abstract List<VideoJuego> leerTodosLosRegistros(String idUsuario) throws ExcepcionDePersistencia;

    @Override
    public abstract void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;

    @Override
    public abstract void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia;
}