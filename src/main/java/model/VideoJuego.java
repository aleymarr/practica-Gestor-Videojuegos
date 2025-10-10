package main.java.model;

import java.io.Serializable;
import java.time.LocalDate;

public class VideoJuego implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String titulo;
    private String genero;
    private String compannia;
    private LocalDate fecha_lanzamiento;
    private int horas_jugadas;
    private boolean esFavorito;
    private String estado;
    private boolean activo; // Nuevo atributo para borrado lógico

    public VideoJuego(String id, String titulo, String genero, String compannia,
            LocalDate fecha_lanzamiento, int horas_jugadas, boolean esFavorito, String estado) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.compannia = compannia;
        this.fecha_lanzamiento = fecha_lanzamiento;
        this.horas_jugadas = horas_jugadas;
        this.esFavorito = esFavorito;
        this.estado = estado;
        this.activo = true; // Por defecto, un nuevo videojuego siempre está activo
    }

    // --- Getters ---
    public String obtenerId() {
        return id;
    }

    public String obtenerTitulo() {
        return titulo;
    }

    public String obtenerGenero() {
        return genero;
    }

    public String obtenerCompannia() {
        return compannia;
    }

    public LocalDate obtenerFecha_Lanzamiento() {
        return fecha_lanzamiento;
    }

    public int obtenerHoras_Jugadas() {
        return horas_jugadas;
    }

    public boolean esFavorito() {
        return esFavorito;
    }

    public String obtenerEstado() {
        return estado;
    }

    public boolean estaActivo() {
        return activo;
    }

    // --- Setters ---
    public void ponerTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void ponerGenero(String genero) {
        this.genero = genero;
    }

    public void ponerCompannia(String compannia) {
        this.compannia = compannia;
    }

    public void ponerFecha_Lanzamiento(LocalDate fecha_lanzamiento) {
        this.fecha_lanzamiento = fecha_lanzamiento;
    }

    public void ponerHoras_Jugadas(int horas_jugadas) {
        this.horas_jugadas = horas_jugadas;
    }

    public void ponerFavorito(boolean favorito) {
        this.esFavorito = favorito;
    }

    public void ponerEstado(String estado) {
        this.estado = estado;
    }

    public void ponerActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %-5s | Título: %-30s | Género: %-15s | Compañía: %-20s | Horas: %-5d | Fav: %-3s | Estado: %-15s",
                id, titulo, genero, compannia, horas_jugadas, (esFavorito ? "Sí" : "No"), estado);
    }
}