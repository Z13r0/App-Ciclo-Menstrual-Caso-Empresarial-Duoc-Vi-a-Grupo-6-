package com.myciclo.api;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de una guía educativa. Se guarda en la tabla "guias" de la base H2.
 * Los nombres de los campos tienen que coincidir con lo que espera la app
 * Android, porque viajan tal cual en el JSON.
 */
@Entity
@Table(name = "guias")
public class Guia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String titulo;

    // el contenido es largo, por eso no se deja el varchar por defecto
    @Column(nullable = false, length = 4000)
    private String contenido;

    @Column(nullable = false, length = 60)
    private String categoria;

    public Guia() {
    }

    public Guia(String titulo, String contenido, String categoria) {
        this.titulo = titulo;
        this.contenido = contenido;
        this.categoria = categoria;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
