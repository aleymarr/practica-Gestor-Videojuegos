package main.java.system;

import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación de la persistencia mediante un fichero binario secuencial
 * (.dat).
 * Escribe los campos de cada objeto uno por uno usando DataOutputStream.
 * Sigue el patrón de leer todo el fichero, modificar en memoria y reescribir
 * todo.
 */
public class FicheroBinario extends GestionFichero {

    // --- PROPIEDADES CORREGIDAS ---
    private static final String SUBDIRECTORIO = "binary";
    public static final String NOMBRE_FICHERO = "videojuegos.dat";

    // --- Métodos de Lectura/Escritura de Fichero ---

    @Override
    public List<VideoJuego> leerTodosLosRegistros(String idUsuario) throws ExcepcionDePersistencia {
        List<VideoJuego> juegos = new ArrayList<>();
        // CORREGIDO: Se pasa el subdirectorio a la llamada del método.
        File fichero = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_FICHERO);
        if (!fichero.exists()) {
            return juegos;
        }

        try (DataInputStream dis = new DataInputStream(new FileInputStream(fichero))) {
            while (dis.available() > 0) {
                String id = dis.readUTF();
                String titulo = dis.readUTF();
                String genero = dis.readUTF();
                String compannia = dis.readUTF();
                LocalDate fecha = LocalDate.parse(dis.readUTF());
                int horas = dis.readInt();
                boolean favorito = dis.readBoolean();
                String estado = dis.readUTF();
                boolean activo = dis.readBoolean();

                VideoJuego juego = new VideoJuego(id, titulo, genero, compannia, fecha, horas, favorito, estado);
                juego.ponerActivo(activo);
                juegos.add(juego);
            }
        } catch (EOFException e) {
            // Fin de fichero alcanzado, es normal y esperado.
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al leer el fichero binario.", e);
        }
        return juegos;
    }

    @Override
    public void escribirTodosLosJuegos(String idUsuario, List<VideoJuego> juegos) throws ExcepcionDePersistencia {
        // CORREGIDO: Se pasa el subdirectorio a la llamada del método.
        File fichero = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_FICHERO);
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(fichero))) {
            for (VideoJuego juego : juegos) {
                dos.writeUTF(juego.obtenerId());
                dos.writeUTF(juego.obtenerTitulo());
                dos.writeUTF(juego.obtenerGenero());
                dos.writeUTF(juego.obtenerCompannia());
                dos.writeUTF(juego.obtenerFecha_Lanzamiento().toString());
                dos.writeInt(juego.obtenerHoras_Jugadas());
                dos.writeBoolean(juego.esFavorito());
                dos.writeUTF(juego.obtenerEstado());
                dos.writeBoolean(juego.estaActivo());
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al escribir en el fichero binario.", e);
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
            return "El fichero para el modo Binario (.dat) aún no ha sido creado.";
        }
        try {
            long tamanoBytes = fichero.length();
            List<VideoJuego> juegos = listaCompletaVideoJuego(idUsuario);
            DecimalFormat df = new DecimalFormat("#.##");
            String tamanoFormateado = (tamanoBytes < 1024) ? tamanoBytes + " B"
                    : df.format(tamanoBytes / 1024.0) + " KB";

            return String.format("--- Análisis de Fichero ---\n" +
                    "Tipo de Almacenamiento: Fichero Binario (.dat)\n" +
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
        String nombreArchivoCopia = "copia_" + marcaDeTiempo + ".dat";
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
                "La importación desde CSV no es compatible con el modo de Fichero Binario.");
    }

    @Override
    public void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(
                "La exportación a CSV no es compatible con el modo de Fichero Binario.");
    }
}