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
    }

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

    public void escribirHoras_Jugadas(int horas_jugadas) {
        this.horas_jugadas = horas_jugadas;
    }

    public void escribirFavorito(boolean favorito) {
        this.esFavorito = favorito;
    }

    public void escribirEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Título: " + titulo + ", Género: " + genero +
                ", Horas: " + horas_jugadas + ", Favorito: " + (esFavorito ? "Sí" : "No") +
                ", Estado: " + estado;
    }
}