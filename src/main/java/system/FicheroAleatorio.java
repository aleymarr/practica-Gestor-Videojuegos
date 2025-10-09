package main.java.system;

import main.java.exception.ExcepcionDePersistencia;
import main.java.model.VideoJuego;

import java.util.List;

/**
 * Implementación de la persistencia mediante acceso aleatorio a un fichero.
 * NOTA: Esta clase está preparada para una futura implementación.
 * Actualmente, sus métodos lanzan una excepción indicando que no están
 * implementados.
 */
public class FicheroAleatorio extends GestionFichero {

    private static final String MENSAJE_NO_IMPLEMENTADO = "Método no implementado todavía para FicheroAleatorio.";

    @Override
    public void guardarVideoJuego(String idUsuario, VideoJuego juego) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public void actualizarVideoJuego(String idUsuario, VideoJuego actualizarJuego) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public void eliminarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public List<VideoJuego> listaCompletaVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public VideoJuego cargarVideoJuego(String idUsuario, String juegoId) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public void exportarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public void importarVideoJuego(String idUsuario, String rutaArchivo) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public void creacionCopia(String idUsuario) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }

    @Override
    public List<VideoJuego> transacionVideoJuego(String idUsuario) throws ExcepcionDePersistencia {
        throw new UnsupportedOperationException(MENSAJE_NO_IMPLEMENTADO);
    }
}