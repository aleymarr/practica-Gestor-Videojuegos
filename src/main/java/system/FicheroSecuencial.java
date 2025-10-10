package main.java.system;

import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Implementación de la persistencia mediante acceso secuencial a un fichero de
 * texto (CSV).
 * Cada videojuego se guarda como una línea en el fichero, con campos separados
 * por punto y coma (;).
 * Esta clase maneja la lectura y escritura completa del fichero para cada
 * operación de modificación.
 * Hereda de GestionFichero, que proporciona la lógica común para la gestión de
 * rutas.
 */
public class FicheroSecuencial extends GestionFichero {

    public static final String NOMBRE_FICHERO = "videojuegos.csv";
    private static final String DELIMITADOR = ";";
    private final Charset codificacion;

    /**
     * Constructor que especifica la codificación de caracteres a utilizar.
     * 
     * @param codificacion El Charset para leer y escribir el fichero.
     */
    public FicheroSecuencial(Charset codificacion) {
        this.codificacion = codificacion;
    }

    // --- Métodos de Conversión (Privados) ---

    private String haciaLineaCsv(VideoJuego juego) {
        return String.join(DELIMITADOR,
                juego.obtenerId(),
                juego.obtenerTitulo(),
                juego.obtenerGenero(),
                juego.obtenerCompannia(),
                juego.obtenerFecha_Lanzamiento().toString(),
                String.valueOf(juego.obtenerHoras_Jugadas()),
                String.valueOf(juego.esFavorito()),
                juego.obtenerEstado(),
                String.valueOf(juego.estaActivo()));
    }

    private VideoJuego desdeLineaCsv(String lineaCsv) throws ExcepcionDePersistencia {
        String[] partes = lineaCsv.split(DELIMITADOR);
        if (partes.length != 9) {
            throw new ExcepcionDePersistencia("Formato CSV incorrecto: se esperaban 9 campos, pero se encontraron "
                    + partes.length + " en la línea: " + lineaCsv);
        }
        try {
            VideoJuego juego = new VideoJuego(partes[0], partes[1], partes[2], partes[3],
                    LocalDate.parse(partes[4]), Integer.parseInt(partes[5]),
                    Boolean.parseBoolean(partes[6]), partes[7]);
            juego.ponerActivo(Boolean.parseBoolean(partes[8]));
            return juego;
        } catch (Exception e) {
            throw new ExcepcionDePersistencia("Error al procesar la línea del fichero: " + lineaCsv, e);
        }
    }

    // --- Métodos de Lectura/Escritura de Fichero ---

    @Override
    public List<VideoJuego> leerTodosLosRegistros(String idUsuario) throws ExcepcionDePersistencia {
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        List<VideoJuego> juegos = new ArrayList<>();
        if (!archivoUsuario.exists()) {
            return juegos;
        }
        try (Scanner lector = new Scanner(new InputStreamReader(new FileInputStream(archivoUsuario), codificacion))) {
            while (lector.hasNextLine()) {
                String linea = lector.nextLine();
                if (!linea.trim().isEmpty()) {
                    juegos.add(desdeLineaCsv(linea));
                }
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al leer el fichero: " + archivoUsuario.getPath(), e);
        }
        return juegos;
    }

    @Override
    public void escribirTodosLosJuegos(String idUsuario, List<VideoJuego> juegos) throws ExcepcionDePersistencia {
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        try (PrintWriter escritor = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(archivoUsuario), codificacion))) {
            for (VideoJuego juego : juegos) {
                escritor.println(haciaLineaCsv(juego));
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error de escritura en el fichero para el usuario: " + idUsuario, e);
        }
    }

    // --- Implementación de Métodos Públicos de SistemaPersistencia ---

    @Override
    public List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        return leerTodosLosRegistros(idUsuario).stream()
                .filter(VideoJuego::estaActivo)
                .collect(Collectors.toList());
    }

    @Override
    public void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia {
        List<VideoJuego> todosLosJuegos = leerTodosLosRegistros(idUsuario);
        boolean yaExiste = todosLosJuegos.stream()
                .anyMatch(j -> j.obtenerId().equals(juego.obtenerId()));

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
            juegoAeliminar.ponerActivo(false); // Borrado lógico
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
        File fichero = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        if (!fichero.exists()) {
            return "El fichero para el modo Secuencial (CSV) aún no ha sido creado.";
        }
        try {
            long tamanoBytes = fichero.length();
            List<VideoJuego> juegosActivos = listaCompletaVideoJuego(idUsuario);
            DecimalFormat df = new DecimalFormat("#.##");
            String tamanoFormateado = (tamanoBytes < 1024) ? tamanoBytes + " B"
                    : df.format(tamanoBytes / 1024.0) + " KB";

            return String.format("--- Análisis de Fichero ---\n" +
                    "Tipo de Almacenamiento: Fichero Secuencial (CSV)\n" +
                    "Ruta del Fichero: %s\n" +
                    "Codificación de Texto: %s\n" +
                    "Número de Registros Activos: %d\n" +
                    "Tamaño en Disco: %s (%d bytes)",
                    fichero.getAbsolutePath(), this.codificacion.displayName(), juegosActivos.size(), tamanoFormateado,
                    tamanoBytes);
        } catch (ExcepcionDePersistencia e) {
            return "Error al analizar el fichero: " + e.getMessage();
        }
    }

    @Override
    public List<File> obtenerFicherosDeDatos(String idUsuario) {
        return Arrays.asList(obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO));
    }

    @Override
    public void creacionCopia(String idUsuario) throws ExcepcionDePersistencia {
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        if (!archivoUsuario.exists()) {
            throw new ExcepcionDePersistencia("No hay datos que respaldar para el usuario: " + idUsuario);
        }

        File directorioCopia = new File(archivoUsuario.getParentFile(), SUBDIRECTORIO_COPIAS);
        if (!directorioCopia.exists()) {
            directorioCopia.mkdirs();
        }

        String marcaDeTiempo = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(java.time.LocalDateTime.now());
        String nombreArchivoCopia = "copia_" + marcaDeTiempo + ".csv";
        File archivoCopia = new File(directorioCopia, nombreArchivoCopia);

        try {
            Files.copy(archivoUsuario.toPath(), archivoCopia.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al crear la copia de seguridad.", e);
        }
    }

    // --- MÉTODOS CORREGIDOS / AÑADIDOS ---

    @Override
    public void importarVideoJuego(String idUsuario, String rutaArchivoFuente) throws ExcepcionDePersistencia {
        File archivoFuente = new File(rutaArchivoFuente);
        if (!archivoFuente.exists()) {
            throw new ExcepcionDePersistencia("El fichero de importación no existe: " + rutaArchivoFuente);
        }

        // Leemos todos los juegos existentes (activos e inactivos) para no perder
        // datos.
        List<VideoJuego> juegosExistentes = leerTodosLosRegistros(idUsuario);

        // Se usa un Scanner con la misma codificación que la clase para leer el fichero
        // a importar.
        try (Scanner lector = new Scanner(
                new InputStreamReader(new FileInputStream(archivoFuente), this.codificacion))) {
            while (lector.hasNextLine()) {
                String linea = lector.nextLine();
                if (!linea.trim().isEmpty()) {
                    VideoJuego juegoImportado = desdeLineaCsv(linea);

                    // Evita duplicados por ID
                    boolean yaExiste = juegosExistentes.stream()
                            .anyMatch(g -> g.obtenerId().equals(juegoImportado.obtenerId()));
                    if (!yaExiste) {
                        juegosExistentes.add(juegoImportado);
                    }
                }
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al leer el fichero de importación: " + rutaArchivoFuente, e);
        }

        escribirTodosLosJuegos(idUsuario, juegosExistentes);
    }

    @Override
    public void exportarVideoJuego(String idUsuario, String rutaArchivoDestino) throws ExcepcionDePersistencia {
        // Para exportar, solo nos interesan los juegos activos.
        List<VideoJuego> juegosActivos = listaCompletaVideoJuego(idUsuario);

        File archivoDestino = new File(rutaArchivoDestino);

        try (PrintWriter escritor = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(archivoDestino), this.codificacion))) {
            for (VideoJuego juego : juegosActivos) {
                escritor.println(haciaLineaCsv(juego));
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error de escritura al exportar el fichero a: " + rutaArchivoDestino, e);
        }
    }
}