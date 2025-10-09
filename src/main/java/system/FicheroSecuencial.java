package main.java.system;

import main.java.model.VideoJuego;
import main.java.exception.ExcepcionDePersistencia;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Implementación de la persistencia mediante acceso secuencial a un fichero de
 * texto (CSV).
 * Cada videojuego se guarda como una línea en el fichero.
 * Los campos están separados por punto y coma (;).
 * Esta clase maneja la lectura y escritura completa del fichero para cada
 * operación.
 * Hereda de GestionFichero, que proporciona la lógica común para la gestión de
 * rutas y directorios.
 * Implementa todos los métodos abstractos definidos en SistemaPersistencia.
 * NOTA: Esta implementación asume que los datos en el fichero están bien
 * formateados.
 */
public class FicheroSecuencial extends GestionFichero {

    private static final String NOMBRE_FICHERO = "videojuegos.csv";
    private static final String DELIMITADOR = ";";

    // --- Métodos de conversión ---

    private String haciaLineaCsv(VideoJuego juego) {
        return String.join(DELIMITADOR,
                juego.obtenerId(),
                juego.obtenerTitulo(),
                juego.obtenerGenero(),
                juego.obtenerCompannia(),
                juego.obtenerFecha_Lanzamiento().toString(),
                String.valueOf(juego.obtenerHoras_Jugadas()),
                String.valueOf(juego.esFavorito()),
                juego.obtenerEstado()); // Añadido el nuevo campo
    }

    private VideoJuego desdeLineaCsv(String lineaCsv) throws ExcepcionDePersistencia {
        String[] partes = lineaCsv.split(DELIMITADOR);
        // Ahora se esperan 8 campos en lugar de 7
        if (partes.length != 8) {
            throw new ExcepcionDePersistencia(
                    "Error de formato en la línea del CSV: se esperaban 8 campos, pero se encontraron "
                            + partes.length);
        }
        try {
            String id = partes[0];
            String titulo = partes[1];
            String genero = partes[2];
            String compannia = partes[3];
            LocalDate fecha_lanzamiento = LocalDate.parse(partes[4]);
            int horas_jugadas = Integer.parseInt(partes[5]);
            boolean esFavorito = Boolean.parseBoolean(partes[6]);
            String estado = partes[7]; // Añadido el nuevo campo
            return new VideoJuego(id, titulo, genero, compannia, fecha_lanzamiento, horas_jugadas, esFavorito, estado);
        } catch (Exception e) {
            throw new ExcepcionDePersistencia("Error al procesar los datos de la línea: " + lineaCsv, e);
        }
    }

    // --- Lógica de persistencia ---

    private void escribirTodosLosJuegos(String idUsuario, List<VideoJuego> juegos) throws ExcepcionDePersistencia {
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        try (PrintWriter escritor = new PrintWriter(new FileWriter(archivoUsuario, false))) { // false para
                                                                                              // sobreescribir
            for (VideoJuego juego : juegos) {
                escritor.println(haciaLineaCsv(juego));
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error de escritura en el fichero para el usuario: " + idUsuario, e);
        }
    }

    @Override
    public List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        List<VideoJuego> juegos = new ArrayList<>();
        if (!archivoUsuario.exists()) {
            return juegos; // Devuelve lista vacía si el fichero no existe aún
        }

        try (Scanner lector = new Scanner(archivoUsuario)) {
            while (lector.hasNextLine()) {
                String linea = lector.nextLine();
                if (!linea.trim().isEmpty()) {
                    juegos.add(desdeLineaCsv(linea));
                }
            }
        } catch (FileNotFoundException e) {
            // Este caso es improbable gracias a la comprobación de .exists() pero se
            // mantiene por seguridad

            return juegos;
        }
        return juegos;
    }

    @Override
    public void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia {
        List<VideoJuego> todosLosJuegos = listaCompletaVideoJuego(idUsuario);
        for (VideoJuego juegoExistente : todosLosJuegos) {
            if (juegoExistente.obtenerId().equals(juego.obtenerId())) {
                throw new ExcepcionDePersistencia(
                        "Operación cancelada: Ya existe un videojuego con el ID " + juego.obtenerId());
            }
        }
        todosLosJuegos.add(juego);
        escribirTodosLosJuegos(idUsuario, todosLosJuegos);
    }

    // El resto de métodos (actualizar, eliminar, etc.) no necesitan cambios ya que
    // leen toda la lista, la modifican en memoria y la vuelcan de nuevo al fichero.
    // Simplemente los pegamos del código anterior.

    @Override
    public void actualizarVideoJuego(String idUsuario, VideoJuego juegoActualizado) throws ExcepcionDePersistencia {
        List<VideoJuego> todoJuegos = listaCompletaVideoJuego(idUsuario);
        boolean encontrado = false;
        for (int i = 0; i < todoJuegos.size(); i++) {
            if (todoJuegos.get(i).obtenerId().equals(juegoActualizado.obtenerId())) {
                todoJuegos.set(i, juegoActualizado);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) {
            throw new ExcepcionDePersistencia(
                    "No se pudo actualizar: No se encontró un videojuego con el ID " + juegoActualizado.obtenerId());
        }
        escribirTodosLosJuegos(idUsuario, todoJuegos);
    }

    @Override
    public void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        List<VideoJuego> todoJuegos = listaCompletaVideoJuego(idUsuario);
        boolean eliminado = todoJuegos.removeIf(juego -> juego.obtenerId().equals(juegoId));

        if (eliminado) {
            escribirTodosLosJuegos(idUsuario, todoJuegos);
        } else {
            throw new ExcepcionDePersistencia("No se pudo eliminar: No se encontró un videojuego con el ID " + juegoId);
        }
    }

    @Override
    public VideoJuego cargarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        return listaCompletaVideoJuego(idUsuario).stream()
                .filter(juego -> juego.obtenerId().equals(juegoId))
                .findFirst()
                .orElseThrow(
                        () -> new ExcepcionDePersistencia("No se encontró ningún videojuego con el ID: " + juegoId));
    }

    @Override
    public void exportarVideoJuego(String idUsuario, String rutaArchivoObjetivo) throws ExcepcionDePersistencia {
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        if (!archivoUsuario.exists()) {
            throw new ExcepcionDePersistencia("No hay datos para exportar para el usuario " + idUsuario);
        }

        try {
            File archivoDestino = new File(rutaArchivoObjetivo);
            File directorioPadre = archivoDestino.getParentFile();
            if (directorioPadre != null && !directorioPadre.exists()) {
                directorioPadre.mkdirs();
            }
            Files.copy(archivoUsuario.toPath(), archivoDestino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | SecurityException e) {
            throw new ExcepcionDePersistencia("Error al exportar los datos a: " + rutaArchivoObjetivo, e);
        }
    }

    @Override
    public void importarVideoJuego(String idUsuario, String rutaArchivoFuente) throws ExcepcionDePersistencia {
        File archivoFuente = new File(rutaArchivoFuente);
        if (!archivoFuente.exists()) {
            throw new ExcepcionDePersistencia("El fichero de importación no existe: " + rutaArchivoFuente);
        }

        List<VideoJuego> juegosExistentes = listaCompletaVideoJuego(idUsuario);

        try (Scanner lector = new Scanner(archivoFuente)) {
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
    public void creacionCopia(String idUsuario) throws ExcepcionDePersistencia {
        File archivoUsuario = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_FICHERO);
        if (!archivoUsuario.exists()) {
            throw new ExcepcionDePersistencia("No hay datos que respaldar para el usuario: " + idUsuario);
        }

        File directorioCopia = new File(archivoUsuario.getParentFile(), SUBDIRECTORIO_COPIAS);
        if (!directorioCopia.exists()) {
            directorioCopia.mkdirs();
        }

        String marcaDeTiempo = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nombreArchivoCopia = "copia_" + marcaDeTiempo + ".csv";
        File archivoCopia = new File(directorioCopia, nombreArchivoCopia);

        try {
            Files.copy(archivoUsuario.toPath(), archivoCopia.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al crear la copia de seguridad.", e);
        }
    }

    @Override
    public List<VideoJuego> transacionVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        // Para ficheros secuenciales, una "transacción" simple es simplemente leer todo
        // el contenido.
        // Si se necesitara lógica adicional (como bloqueo de fichero, etc.), se podría
        // implementar aquí.

        return listaCompletaVideoJuego(idUsuario);
    }

}