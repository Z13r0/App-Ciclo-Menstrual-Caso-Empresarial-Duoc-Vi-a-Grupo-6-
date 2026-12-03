package com.myciclo.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de las guías educativas.
 *
 *   GET    /api/guias                -> todas (es el que consume la app)
 *   GET    /api/guias?categoria=...  -> filtradas por categoría
 *   GET    /api/guias/{id}           -> una
 *   POST   /api/guias                -> crear
 *   PUT    /api/guias/{id}           -> actualizar
 *   DELETE /api/guias/{id}           -> borrar
 *
 * El GET sin parámetros devuelve exactamente la misma forma de antes, para que
 * la app Android no necesite ningún cambio.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GuiaController {

    private final GuiaService service;

    public GuiaController(GuiaService service) {
        this.service = service;
    }

    @GetMapping("/guias")
    public List<Guia> obtenerGuias(@RequestParam(required = false) String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return service.listar();
        }
        return service.listarPorCategoria(categoria);
    }

    @GetMapping("/guias/{id}")
    public ResponseEntity<Guia> obtenerGuia(@PathVariable Integer id) {
        return service.buscar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/guias")
    public ResponseEntity<Guia> crearGuia(@RequestBody Guia guia) {
        Guia creada = service.crear(guia);
        return ResponseEntity.created(URI.create("/api/guias/" + creada.getId())).body(creada);
    }

    @PutMapping("/guias/{id}")
    public ResponseEntity<Guia> actualizarGuia(@PathVariable Integer id, @RequestBody Guia guia) {
        return service.actualizar(id, guia)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/guias/{id}")
    public ResponseEntity<Void> borrarGuia(@PathVariable Integer id) {
        if (service.borrar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
