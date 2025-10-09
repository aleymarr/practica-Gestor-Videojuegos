package main.java.system;

import java.io.File;

/**
 * Clase abstracta que actúa como elemento padre para las implementaciones de
 * persistencia
 * basadas en ficheros (SequentialFile y RandomFile).
 * Contiene la lógica común para la gestión de rutas y directorios.
 * Hereda de SistemaPersistencia, por lo que obliga a implementar todos los
 * métodos abstractos definidos allí.
 */

public abstract class GestionFichero extends SistemaPersistencia {

    protected static final String DIRECTORIO_RAIZ = "data";
    protected static final String SUBDIRECTORIO_COPIAS = "backup";

    /**
     * Obtiene el objeto File correspondiente al fichero de datos de un usuario.
     * Crea los directorios necesarios si no existen.
     * 
     * @param idUsuario     El identificador del usuario.
     * @param nombreFichero El nombre del archivo a gestionar (ej:
     *                      "videojuegos.csv").
     * @return Un objeto File apuntando al fichero de datos del usuario.
     */
    protected File obtenerRutaFicheroUsuario(String idUsuario, String nombreFichero) {
        File directorioUsuario = new File(DIRECTORIO_RAIZ, idUsuario);
        if (!directorioUsuario.exists()) {
            directorioUsuario.mkdirs(); // Crea el directorio del usuario si no existe
        }
        return new File(directorioUsuario, nombreFichero);
    }
}