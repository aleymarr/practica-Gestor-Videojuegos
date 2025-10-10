package main.java.system;

import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementación de la persistencia mediante acceso aleatorio a ficheros.
 * Utiliza un fichero de índice (.idx) con registros de tamaño fijo para
 * localizar
 * los objetos serializados de tamaño variable en un fichero de datos (.dat).
 */
public class FicheroAleatorio extends GestionFichero {

    private static final String EXTENSION_DATOS = ".dat";
    private static final String EXTENSION_INDICE = ".idx";
    private static final String NOMBRE_BASE = "videojuegos";

    // --- Definición del tamaño fijo para los registros del índice ---
    private static final int TAMANIO_ID = 36; // Suficiente para un UUID o IDs largos
    // long (8 bytes) + int (4 bytes) + boolean (1 byte) + String en bytes
    private static final int TAMANIO_REGISTRO_INDICE = TAMANIO_ID + Long.BYTES + Integer.BYTES + 1;

    /**
     * Clase interna para representar y gestionar un registro en el fichero de
     * índice.
     */
    private static class RegistroIndice {
        private String id;
        private long posicion;
        private int longitud;
        private boolean activo;

        RegistroIndice(String id, long posicion, int longitud, boolean activo) {
            this.id = id;
            this.posicion = posicion;
            this.longitud = longitud;
            this.activo = activo;
        }

        /**
         * Escribe el registro en la posición actual del fichero de acceso aleatorio.
         */
        public void escribir(RandomAccessFile raf) throws IOException {
            // Escribir ID con tamaño fijo
            StringBuffer sb = new StringBuffer(id);
            sb.setLength(TAMANIO_ID);
            raf.writeBytes(sb.toString());

            // Escribir resto de campos
            raf.writeLong(posicion);
            raf.writeInt(longitud);
            raf.writeBoolean(activo);
        }

        /** Lee un registro desde la posición actual del fichero de acceso aleatorio. */
        public static RegistroIndice leer(RandomAccessFile raf) throws IOException {
            byte[] bufferId = new byte[TAMANIO_ID];
            raf.readFully(bufferId);
            String id = new String(bufferId).trim(); // trim() para quitar espacios de relleno

            long posicion = raf.readLong();
            int longitud = raf.readInt();
            boolean activo = raf.readBoolean();

            return new RegistroIndice(id, posicion, longitud, activo);
        }
    }

    // --- Métodos de Ayuda ---

    /** Busca un registro en el fichero de índice por su ID. */
    private RegistroIndice buscarIndicePorId(String idUsuario, String id) throws ExcepcionDePersistencia {
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_INDICE);
        if (!ficheroIndice.exists()) {
            return null;
        }
        try (RandomAccessFile raf = new RandomAccessFile(ficheroIndice, "r")) {
            long numeroRegistros = raf.length() / TAMANIO_REGISTRO_INDICE;
            for (int i = 0; i < numeroRegistros; i++) {
                raf.seek(i * TAMANIO_REGISTRO_INDICE);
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

    /** Serializa un objeto VideoJuego a un array de bytes. */
    /** Cambios */
    private byte[] serializar(VideoJuego juego) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(juego);
            return bos.toByteArray();
        }
    }

    /** Deserializa un array de bytes a un objeto VideoJuego. */
    private VideoJuego deserializar(byte[] datos) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(datos);
                ObjectInputStream ois = new ObjectInputStream(bis)) {
            return (VideoJuego) ois.readObject();
        }
    }

    // --- Implementación de Métodos de la Interfaz ---

    @Override
    public void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia {
        if (buscarIndicePorId(idUsuario, juego.obtenerId()) != null) {
            throw new ExcepcionDePersistencia("Ya existe un videojuego con el ID: " + juego.obtenerId());
        }

        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_DATOS);
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_INDICE);

        try (RandomAccessFile rafDatos = new RandomAccessFile(ficheroDatos, "rw");
                RandomAccessFile rafIndice = new RandomAccessFile(ficheroIndice, "rw")) {

            byte[] datosJuego = serializar(juego);

            // Escribir en el fichero de datos (siempre al final)
            long posicion = rafDatos.length();
            rafDatos.seek(posicion);
            rafDatos.write(datosJuego);

            // Escribir en el fichero de índice (siempre al final)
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

        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_DATOS);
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
        List<VideoJuego> juegos = new ArrayList<>();
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_INDICE);
        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_DATOS);

        if (!ficheroIndice.exists() || !ficheroDatos.exists()) {
            return juegos;
        }

        try (RandomAccessFile rafIndice = new RandomAccessFile(ficheroIndice, "r");
                RandomAccessFile rafDatos = new RandomAccessFile(ficheroDatos, "r")) {

            long numeroRegistros = rafIndice.length() / TAMANIO_REGISTRO_INDICE;
            for (int i = 0; i < numeroRegistros; i++) {
                rafIndice.seek(i * TAMANIO_REGISTRO_INDICE);
                RegistroIndice registro = RegistroIndice.leer(rafIndice);

                if (registro.activo) {
                    rafDatos.seek(registro.posicion);
                    byte[] buffer = new byte[registro.longitud];
                    rafDatos.readFully(buffer);
                    juegos.add(deserializar(buffer));
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new ExcepcionDePersistencia("Error al listar los videojuegos.", e);
        }
        return juegos;
    }

    @Override
    public void actualizarVideoJuego(String idUsuario, VideoJuego juegoActualizado) throws ExcepcionDePersistencia {
        // La estrategia es marcar el antiguo como borrado y añadir el nuevo al final.
        // La compactación limpiará los datos antiguos.
        eliminarVideoJuego(idUsuario, juegoActualizado.obtenerId());
        // Nos aseguramos de que el juego a guardar esté activo
        juegoActualizado.ponerActivo(true);
        guardarVideoJuego(idUsuario, juegoActualizado);
    }

    @Override
    public void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_INDICE);
        if (!ficheroIndice.exists()) {
            throw new ExcepcionDePersistencia("No se encontró un videojuego con el ID " + juegoId);
        }

        try (RandomAccessFile rafIndice = new RandomAccessFile(ficheroIndice, "rw")) {
            long numeroRegistros = rafIndice.length() / TAMANIO_REGISTRO_INDICE;
            for (int i = 0; i < numeroRegistros; i++) {
                long posicionRegistro = i * TAMANIO_REGISTRO_INDICE;
                rafIndice.seek(posicionRegistro);
                RegistroIndice registro = RegistroIndice.leer(rafIndice);

                if (registro.id.equals(juegoId) && registro.activo) {
                    registro.activo = false; // Borrado lógico
                    rafIndice.seek(posicionRegistro); // Volvemos a la posición para sobrescribir
                    registro.escribir(rafIndice);
                    return; // Termina la función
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

        // Nombres de ficheros temporales
        File ficheroDatosTemp = new File(
                obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_DATOS).getAbsolutePath() + ".tmp");
        File ficheroIndiceTemp = new File(
                obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_INDICE).getAbsolutePath() + ".tmp");

        // Escribimos los datos activos en los ficheros temporales
        try (RandomAccessFile rafDatosTemp = new RandomAccessFile(ficheroDatosTemp, "rw");
                RandomAccessFile rafIndiceTemp = new RandomAccessFile(ficheroIndiceTemp, "rw")) {

            for (VideoJuego juego : juegosActivos) {
                byte[] datosJuego = serializar(juego);
                long posicion = rafDatosTemp.length();
                rafDatosTemp.seek(posicion);
                rafDatosTemp.write(datosJuego);

                RegistroIndice nuevoRegistro = new RegistroIndice(juego.obtenerId(), posicion, datosJuego.length, true);
                rafIndiceTemp.seek(rafIndiceTemp.length());
                nuevoRegistro.escribir(rafIndiceTemp);
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error durante la creación de ficheros temporales para compactar.", e);
        }

        // Reemplazar los ficheros originales con los temporales
        File ficheroDatosOriginal = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_DATOS);
        File ficheroIndiceOriginal = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_INDICE);

        try {
            ficheroDatosOriginal.delete();
            ficheroIndiceOriginal.delete();
            if (!ficheroDatosTemp.renameTo(ficheroDatosOriginal)
                    || !ficheroIndiceTemp.renameTo(ficheroIndiceOriginal)) {
                throw new IOException("No se pudo renombrar los ficheros temporales.");
            }
        } catch (IOException e) {
            throw new ExcepcionDePersistencia("Error al reemplazar los ficheros originales durante la compactación.",
                    e);
        }
    }

    // El resto de métodos (importar, exportar, copia) pueden delegar en la lógica
    // ya existente
    // o requerir implementaciones específicas si el formato cambia.
    // Por simplicidad, la copia de seguridad copiará ambos ficheros.

    @Override
    public void creacionCopia(String idUsuario) throws ExcepcionDePersistencia {
        File dirUsuario = new File(DIRECTORIO_RAIZ, idUsuario);
        File dirCopia = new File(dirUsuario, SUBDIRECTORIO_COPIAS);
        if (!dirCopia.exists()) {
            dirCopia.mkdirs();
        }

        String marcaDeTiempo = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        File ficheroDatos = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_DATOS);
        File ficheroIndice = obtenerRutaFicheroUsuario(idUsuario, NOMBRE_BASE + EXTENSION_INDICE);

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

    // Los métodos de importación/exportación a CSV se mantienen conceptualmente,
    // pero ahora operan sobre la lista de objetos.
    // ... (Estos métodos se dejan como ejercicio o se pueden implementar siguiendo
    // la lógica de FicheroSecuencial
    // usando listaCompletaVideojuego para obtener los datos y guardarVideojuego
    // para insertarlos)
    @Override
    public void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(
                "Exportar a CSV no está implementado para FicheroAleatorio en este momento.");
    }

    @Override
    public void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(
                "Importar desde CSV no está implementado para FicheroAleatorio en este momento.");
    }

    @Override
    public List<VideoJuego> transacionVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        return listaCompletaVideoJuego(idUsuario);
    }
}