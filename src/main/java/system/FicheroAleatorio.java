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
 * Implementación de la persistencia mediante acceso aleatorio a ficheros.
 * Utiliza un fichero de índice (.idx) con registros de tamaño fijo para
 * localizar
 * los objetos serializados de tamaño variable en un fichero de datos (.dat).
 */
public class FicheroAleatorio extends GestionFichero {

    // --- PROPIEDADES CORREGIDAS Y COMPLETAS ---
    private static final String SUBDIRECTORIO = "random";
    private static final String NOMBRE_BASE = "videojuegos"; // Constante que faltaba
    private static final String EXTENSION_DATOS = ".dat";
    private static final String EXTENSION_INDICE = ".idx"; // Constante que faltaba

    private static final int TAMANIO_ID = 36; // Suficiente para un UUID
    private static final int TAMANIO_REGISTRO_INDICE = TAMANIO_ID + Long.BYTES + Integer.BYTES + 1; // ID + pos + len +
                                                                                                    // activo

    /**
     * Clase interna para representar y gestionar un registro en el fichero de
     * índice.
     */
    private static class RegistroIndice {
        String id;
        long posicion;
        int longitud;
        boolean activo;

        RegistroIndice(String id, long posicion, int longitud, boolean activo) {
            this.id = id;
            this.posicion = posicion;
            this.longitud = longitud;
            this.activo = activo;
        }

        public void escribir(RandomAccessFile raf) throws IOException {
            StringBuffer sb = new StringBuffer(id);
            sb.setLength(TAMANIO_ID);
            raf.writeBytes(sb.toString());
            raf.writeLong(posicion);
            raf.writeInt(longitud);
            raf.writeBoolean(activo);
        }

        public static RegistroIndice leer(RandomAccessFile raf) throws IOException {
            byte[] bufferId = new byte[TAMANIO_ID];
            raf.readFully(bufferId);
            String id = new String(bufferId).trim();
            long posicion = raf.readLong();
            int longitud = raf.readInt();
            boolean activo = raf.readBoolean();
            return new RegistroIndice(id, posicion, longitud, activo);
        }
    }

    // --- Métodos de Ayuda (Privados) ---

    private RegistroIndice buscarIndicePorId(String idUsuario, String id) throws ExcepcionDePersistencia {
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE);
        if (!ficheroIndice.exists()) {
            return null;
        }
        try (RandomAccessFile raf = new RandomAccessFile(ficheroIndice, "r")) {
            long numeroRegistros = raf.length() / TAMANIO_REGISTRO_INDICE;
            for (int i = 0; i < numeroRegistros; i++) {
                raf.seek((long) i * TAMANIO_REGISTRO_INDICE);
                RegistroIndice registro = RegistroIndice.leer(raf);
                if (registro.id.equals(id)) {
                    return registro;
                }
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al buscar en el fichero de índice.", e);
        }
        return null;
    }

    private byte[] serializar(VideoJuego juego) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(juego);
            return bos.toByteArray();
        }
    }

    private VideoJuego deserializar(byte[] datos) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(datos);
                ObjectInputStream ois = new ObjectInputStream(bis)) {
            return (VideoJuego) ois.readObject();
        }
    }

    // --- Implementación de Métodos de SistemaPersistencia ---

    @Override
    public void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia {
        RegistroIndice existente = buscarIndicePorId(idUsuario, juego.obtenerId());
        if (existente != null && existente.activo) {
            throw new ExcepcionDePersistencia("Ya existe un videojuego activo con el ID: " + juego.obtenerId());
        }

        // CORREGIDO: Se pasan 3 parámetros a la llamada del método.
        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_DATOS);
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE);

        try (RandomAccessFile rafDatos = new RandomAccessFile(ficheroDatos, "rw");
                RandomAccessFile rafIndice = new RandomAccessFile(ficheroIndice, "rw")) {

            byte[] datosJuego = serializar(juego);
            long posicion = rafDatos.length();
            rafDatos.seek(posicion);
            rafDatos.write(datosJuego);

            RegistroIndice nuevoRegistro = new RegistroIndice(juego.obtenerId(), posicion, datosJuego.length, true);
            rafIndice.seek(rafIndice.length());
            nuevoRegistro.escribir(rafIndice);

        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al guardar el videojuego.", e);
        }
    }

    @Override
    public VideoJuego cargarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        RegistroIndice registro = buscarIndicePorId(idUsuario, juegoId);

        if (registro == null || !registro.activo) {
            throw new ExcepcionDePersistencia("No se encontró un videojuego activo con el ID: " + juegoId);
        }

        // CORREGIDO: Se pasan 3 parámetros a la llamada del método.
        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_DATOS);
        try (RandomAccessFile rafDatos = new RandomAccessFile(ficheroDatos, "r")) {
            rafDatos.seek(registro.posicion);
            byte[] buffer = new byte[registro.longitud];
            rafDatos.readFully(buffer);
            return deserializar(buffer);
        } catch (IOException | ClassNotFoundException e) {
            throw new ExcepcionDePersistencia("Error al cargar el videojuego desde el fichero de datos.", e);
        }
    }

    @Override
    public List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        return leerTodosLosRegistros(idUsuario).stream()
                .filter(VideoJuego::estaActivo)
                .collect(Collectors.toList());
    }

    @Override
    public void actualizarVideoJuego(String idUsuario, VideoJuego juegoActualizado) throws ExcepcionDePersistencia {
        RegistroIndice registroExistente = buscarIndicePorId(idUsuario, juegoActualizado.obtenerId());
        if (registroExistente == null) {
            throw new ExcepcionDePersistencia(
                    "No se puede actualizar un videojuego que no existe. ID: " + juegoActualizado.obtenerId());
        }

        eliminarVideoJuego(idUsuario, juegoActualizado.obtenerId());
        juegoActualizado.ponerActivo(true);
        guardarVideoJuego(idUsuario, juegoActualizado);
    }

    @Override
    public void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        // CORREGIDO: Se pasan 3 parámetros a la llamada del método.
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE);
        if (!ficheroIndice.exists()) {
            throw new ExcepcionDePersistencia("No se encontró un videojuego con el ID " + juegoId);
        }

        try (RandomAccessFile rafIndice = new RandomAccessFile(ficheroIndice, "rw")) {
            long numeroRegistros = rafIndice.length() / TAMANIO_REGISTRO_INDICE;
            for (int i = 0; i < numeroRegistros; i++) {
                long posicionRegistro = (long) i * TAMANIO_REGISTRO_INDICE;
                rafIndice.seek(posicionRegistro);
                RegistroIndice registro = RegistroIndice.leer(rafIndice);

                if (registro.id.equals(juegoId) && registro.activo) {
                    registro.activo = false; // Borrado lógico
                    rafIndice.seek(posicionRegistro);
                    registro.escribir(rafIndice);
                    return;
                }
            }
            throw new ExcepcionDePersistencia("No se encontró un videojuego activo con el ID " + juegoId);
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al realizar el borrado lógico.", e);
        }
    }

    @Override
    public void compactarDatos(String idUsuario) throws ExcepcionDePersistencia {
        List<VideoJuego> juegosActivos = listaCompletaVideoJuego(idUsuario);
        escribirTodosLosJuegos(idUsuario, juegosActivos);
    }

    @Override
    public List<VideoJuego> leerTodosLosRegistros(String idUsuario) throws ExcepcionDePersistencia {
        List<VideoJuego> todosLosJuegos = new ArrayList<>();
        // CORREGIDO: Se pasan 3 parámetros a la llamada del método.
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE);
        if (!ficheroIndice.exists()) {
            return todosLosJuegos;
        }

        try (RandomAccessFile rafIndice = new RandomAccessFile(ficheroIndice, "r");
                RandomAccessFile rafDatos = new RandomAccessFile(
                        // CORREGIDO: Se pasan 3 parámetros a la llamada del método.
                        obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_DATOS), "r")) {

            long numRegistros = rafIndice.length() / TAMANIO_REGISTRO_INDICE;
            for (int i = 0; i < numRegistros; i++) {
                rafIndice.seek((long) i * TAMANIO_REGISTRO_INDICE);
                RegistroIndice registro = RegistroIndice.leer(rafIndice);

                rafDatos.seek(registro.posicion);
                byte[] buffer = new byte[registro.longitud];
                rafDatos.readFully(buffer);
                todosLosJuegos.add(deserializar(buffer));
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new ExcepcionDePersistencia("Error al leer todos los registros para migración.", e);
        }
        return todosLosJuegos;
    }

    @Override
    public void escribirTodosLosJuegos(String idUsuario, List<VideoJuego> juegos) throws ExcepcionDePersistencia {
        // CORREGIDO: Se pasan 3 parámetros a la llamada del método.
        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_DATOS);
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE);

        ficheroDatos.delete();
        ficheroIndice.delete();

        try (RandomAccessFile rafDatos = new RandomAccessFile(ficheroDatos, "rw");
                RandomAccessFile rafIndice = new RandomAccessFile(ficheroIndice, "rw")) {

            for (VideoJuego juego : juegos) {
                byte[] datosJuego = serializar(juego);
                long posicion = rafDatos.length();
                rafDatos.seek(posicion);
                rafDatos.write(datosJuego);

                RegistroIndice nuevoRegistro = new RegistroIndice(juego.obtenerId(), posicion, datosJuego.length,
                        juego.estaActivo());
                rafIndice.seek(rafIndice.length());
                nuevoRegistro.escribir(rafIndice);
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al reconstruir ficheros durante la escritura total.", e);
        }
    }

    @Override
    public String analizarFichero(String idUsuario) {
        // CORREGIDO: Se pasan 3 parámetros a las llamadas del método.
        File fDatos = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_DATOS);
        File fIndice = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE);

        if (!fDatos.exists() || !fIndice.exists()) {
            return "Los ficheros para el modo Acceso Aleatorio aún no han sido creados.";
        }
        try {
            long tamanoDatos = fDatos.length();
            long tamanoIndice = fIndice.length();
            long tamanoTotal = tamanoDatos + tamanoIndice;
            List<VideoJuego> juegos = listaCompletaVideoJuego(idUsuario);
            DecimalFormat df = new DecimalFormat("#.##");
            String tamanoFormateado = (tamanoTotal < 1024) ? tamanoTotal + " B"
                    : df.format(tamanoTotal / 1024.0) + " KB";

            return String.format("--- Análisis de Fichero ---\n" +
                    "Tipo de Almacenamiento: Fichero de Acceso Aleatorio\n" +
                    "Ruta Fichero Datos: %s\n" +
                    "Ruta Fichero Índice: %s\n" +
                    "Número de Registros Activos: %d\n" +
                    "Tamaño Total en Disco: %s (%d bytes)",
                    fDatos.getAbsolutePath(), fIndice.getAbsolutePath(), juegos.size(), tamanoFormateado, tamanoTotal);
        } catch (ExcepcionDePersistencia e) {
            return "Error al analizar los ficheros: " + e.getMessage();
        }
    }

    @Override
    public void creacionCopia(String idUsuario) throws ExcepcionDePersistencia {
        File dirCopia = obtenerRutaDirectorioBackup(idUsuario);
        String marcaDeTiempo = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(java.time.LocalDateTime.now());

        // CORREGIDO: Se pasan 3 parámetros a las llamadas del método.
        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_DATOS);
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE);

        File copiaDatos = new File(dirCopia, NOMBRE_BASE + "_" + marcaDeTiempo + EXTENSION_DATOS);
        File copiaIndice = new File(dirCopia, NOMBRE_BASE + "_" + marcaDeTiempo + EXTENSION_INDICE);

        try {
            if (ficheroDatos.exists())
                Files.copy(ficheroDatos.toPath(), copiaDatos.toPath(), StandardCopyOption.REPLACE_EXISTING);
            if (ficheroIndice.exists())
                Files.copy(ficheroIndice.toPath(), copiaIndice.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ExcepcionDePersistencia(
                    "Error al crear la copia de seguridad de los ficheros de acceso aleatorio.", e);
        }
    }

    @Override
    public List<File> obtenerFicherosDeDatos(String idUsuario) {
        // CORREGIDO: Se pasan 3 parámetros a las llamadas del método.
        return Arrays.asList(
                obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_DATOS),
                obtenerRutaFicheroUsuario(idUsuario, SUBDIRECTORIO, NOMBRE_BASE + EXTENSION_INDICE));
    }

    @Override
    public void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(
                "La importación desde CSV no es compatible con el modo de Fichero Aleatorio.");
    }

    @Override
    public void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(
                "La exportación a CSV no es compatible con el modo de Fichero Aleatorio.");
    }
}