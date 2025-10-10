package main.java.system;

import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación de la persistencia mediante serialización de objetos Java
 * (.obj).
 * Guarda y lee la lista completa de videojuegos como un único objeto en el
 * fichero.
 * Esta es la forma más directa de persistir objetos en Java.
 */
public class FicheroObjetos extends GestionFichero {

    // --- PROPIEDADES CORREGIDAS ---
    private static final String SUBDIRECTORIO = "object";
    public static final String NOMBRE_FICHERO = "videojuegos.obj";

    // --- Métodos de Lectura/Escritura de Fichero (Centrales) ---

    @Override
    @SuppressWarnings("unchecked")
    public List<VideoJuego> leerTodosLosRegistros(String idUsuario) throws ExcepcionDePersistencia {
        // CORREGIDO: Se pasa el subdirectorio a la llamada del método.
        File fichero = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_FICHERO);
        if (!fichero.exists() || fichero.length() == 0) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            return (List<VideoJuego>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new ExcepcionDePersistencia("Error al leer el fichero de objetos.", e);
        }
    }

    @Override
    public void escribirTodosLosJuegos(String idUsuario, List<VideoJuego> juegos) throws ExcepcionDePersistencia {
        // CORREGIDO: Se pasa el subdirectorio a la llamada del método.
        File fichero = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_FICHERO);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            oos.writeObject(juegos);
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al escribir en el fichero de objetos.", e);
        }
    }

    // --- Implementación de Métodos Públicos ---

    @Override
    public List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        return leerTodosLosRegistros(idUsuario).stream()
                .filter(VideoJuego::estaActivo)
                .collect(Collectors.toList());
    }

    @Override
    public void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia {
        List<VideoJuego> todosLosJuegos = leerTodosLosRegistros(idUsuario);
        boolean yaExiste = todosLosJuegos.stream().anyMatch(j -> j.obtenerId().equals(juego.obtenerId()));
        if (yaExiste) {
            throw new ExcepcionDePersistencia(
                    "Operación cancelada: Ya existe un videojuego con el ID " + juego.obtenerId());
        }
        todosLosJuegos.add(juego);
        escribirTodosLosJuegos(idUsuario, todosLosJuegos);
    }

    @Override
    public void actualizarVideoJuego(String idUsuario, VideoJuego juegoActualizado) throws ExcepcionDePersistencia {
        List<VideoJuego> todosLosJuegos = leerTodosLosRegistros(idUsuario);
        boolean encontrado = false;
        for (int i = 0; i < todosLosJuegos.size(); i++) {
            if (todosLosJuegos.get(i).obtenerId().equals(juegoActualizado.obtenerId())) {
                todosLosJuegos.set(i, juegoActualizado);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) {
            throw new ExcepcionDePersistencia(
                    "No se pudo actualizar: No se encontró un videojuego con el ID " + juegoActualizado.obtenerId());
        }
        escribirTodosLosJuegos(idUsuario, todosLosJuegos);
    }

    @Override
    public void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        List<VideoJuego> todosLosJuegos = leerTodosLosRegistros(idUsuario);
        VideoJuego juegoAeliminar = todosLosJuegos.stream()
                .filter(j -> j.obtenerId().equals(juegoId) && j.estaActivo())
                .findFirst()
                .orElse(null);

        if (juegoAeliminar != null) {
            juegoAeliminar.ponerActivo(false);
            escribirTodosLosJuegos(idUsuario, todosLosJuegos);
        } else {
            throw new ExcepcionDePersistencia("No se encontró un videojuego activo con el ID " + juegoId);
        }
    }

    @Override
    public void compactarDatos(String idUsuario) throws ExcepcionDePersistencia {
        List<VideoJuego> juegosActivos = listaCompletaVideoJuego(idUsuario);
        escribirTodosLosJuegos(idUsuario, juegosActivos);
    }

    @Override
    public VideoJuego cargarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        return listaCompletaVideoJuego(idUsuario).stream()
                .filter(juego -> juego.obtenerId().equals(juegoId))
                .findFirst()
                .orElseThrow(() -> new ExcepcionDePersistencia(
                        "No se encontró ningún videojuego activo con el ID: " + juegoId));
    }

    @Override
    public String analizarFichero(String idUsuario) {
        // CORREGIDO: Se pasa el subdirectorio a la llamada del método.
        File fichero = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_FICHERO);
        if (!fichero.exists()) {
            return "El fichero para el modo de Objetos (.obj) aún no ha sido creado.";
        }
        try {
            long tamanoBytes = fichero.length();
            List<VideoJuego> juegos = listaCompletaVideoJuego(idUsuario);
            DecimalFormat df = new DecimalFormat("#.##");
            String tamanoFormateado = (tamanoBytes < 1024) ? tamanoBytes + " B"
                    : df.format(tamanoBytes / 1024.0) + " KB";

            return String.format("--- Análisis de Fichero ---\n" +
                    "Tipo de Almacenamiento: Fichero de Objetos (.obj)\n" +
                    "Ruta del Fichero: %s\n" +
                    "Número de Registros Activos: %d\n" +
                    "Tamaño en Disco: %s (%d bytes)",
                    fichero.getAbsolutePath(), juegos.size(), tamanoFormateado, tamanoBytes);
        } catch (ExcepcionDePersistencia e) {
            return "Error al analizar el fichero: " + e.getMessage();
        }
    }

    @Override
    public void creacionCopia(String idUsuario) throws ExcepcionDePersistencia {
        // CORREGIDO: Se pasa el subdirectorio a la llamada del método.
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_FICHERO);
        if (!archivoUsuario.exists()) {
            throw new ExcepcionDePersistencia("No hay datos que respaldar para el usuario: " + idUsuario);
        }
        // CORREGIDO: Se usa el método centralizado para obtener la ruta de backup.
        File directorioCopia = obtenerRutaDirectorioBackup(idUsuario);

        String marcaDeTiempo = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(java.time.LocalDateTime.now());
        String nombreArchivoCopia = "copia_" + marcaDeTiempo + ".obj";
        File archivoCopia = new File(directorioCopia, nombreArchivoCopia);
        try {
            Files.copy(archivoUsuario.toPath(), archivoCopia.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al crear la copia de seguridad.", e);
        }
    }

    @Override
    public List<File> obtenerFicherosDeDatos(String idUsuario) {
        // CORREGIDO: Se pasa el subdirectorio a la llamada del método.
        return Arrays.asList(obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_FICHERO));
    }

    @Override
    public void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(
                "La importación desde CSV no es compatible con el modo de Fichero de Objetos.");
    }

    @Override
    public void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(
                "La exportación a CSV no es compatible con el modo de Fichero de Objetos.");
    }
}