package com.myciclo.api;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acceso a la tabla "guias". Spring Data genera la implementacion a partir de
 * esta interfaz, incluyendo la consulta por categoria a partir del nombre del
 * metodo.
 */
public interface GuiaRepository extends JpaRepository<Guia, Integer> {

    List<Guia> findByCategoriaIgnoreCase(String categoria);
}
