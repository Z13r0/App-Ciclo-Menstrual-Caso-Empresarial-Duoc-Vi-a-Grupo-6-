package com.myciclo.api;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Lógica de las guías educativas. Los datos viven en la base H2 a través de
 * GuiaRepository. Solo contenido educativo: el diario de la usuaria nunca sale
 * de su teléfono.
 */
@Service
public class GuiaService {

    private final GuiaRepository repositorio;

    public GuiaService(GuiaRepository repositorio) {
        this.repositorio = repositorio;
    }

    // la primera vez que arranca la tabla está vacía y la llenamos con el
    // contenido base. si ya hay datos no se toca nada, para no pisar lo que la
    // empresa haya cargado después.
    @PostConstruct
    public void cargarDatosIniciales() {
        if (repositorio.count() > 0) {
            return;
        }
        repositorio.saveAll(List.of(
                new Guia(
                        "Cómo usar EVA en 4 pasos",
                        "1. Tomar: deja una pequeña muestra de saliva en el portaobjeto.\n" +
                                "2. Secar: espera que se seque por completo (aprox. una hora).\n" +
                                "3. Observar: enciende EVA y mira el patrón con el aumento 50x.\n" +
                                "4. Registrar: anota el resultado en la app myCiclo.",
                        "Manual"
                ),
                new Guia(
                        "¿Qué significa el patrón de helecho?",
                        "Antes de la ovulación suben los estrógenos y la saliva seca puede formar " +
                                "cristales parecidos a hojas de helecho. El primer helecho marca el inicio " +
                                "de la ventana fértil, que dura los 8 días siguientes.",
                        "Educación"
                ),
                new Guia(
                        "¿EVA es un método anticonceptivo?",
                        "No. EVA es una herramienta de autoconocimiento y educación. No reemplaza " +
                                "una evaluación clínica ni un método anticonceptivo.",
                        "Preguntas frecuentes"
                ),
                new Guia(
                        "Duración de la ventana fértil",
                        "La ventana fértil en EVA comienza el día del primer patrón de helecho " +
                                "y se mantiene durante los 8 días siguientes. No indica por sí sola que " +
                                "la ovulación ya ocurrió.",
                        "Educación"
                ),
                new Guia(
                        "El estrógeno y la saliva",
                        "Durante la fase folicular el estrógeno eleva la concentración de sales " +
                                "en la saliva. Al secarse puede formar cristales tipo helecho. EVA observa " +
                                "ese efecto visual, no mide hormonas directamente.",
                        "Educación"
                ),
                new Guia(
                        "Cuidado del dispositivo EVA",
                        "Limpia el lente y el portaobjeto con un paño seco. No uses agua. " +
                                "Carga con USB-C. Es reutilizable y está pensado para uso continuo.",
                        "Manual"
                ),
                new Guia(
                        "Privacidad de tus datos",
                        "El diario de observaciones se guarda solo en tu celular. " +
                                "La app no envía tus registros personales a ningún servidor. " +
                                "Solo se descarga contenido educativo (guías).",
                        "Preguntas frecuentes"
                )
        ));
    }

    public List<Guia> listar() {
        return repositorio.findAll();
    }

    public List<Guia> listarPorCategoria(String categoria) {
        return repositorio.findByCategoriaIgnoreCase(categoria);
    }

    public Optional<Guia> buscar(Integer id) {
        return repositorio.findById(id);
    }

    public Guia crear(Guia guia) {
        // el id lo asigna la base, no el cliente
        guia.setId(null);
        return repositorio.save(guia);
    }

    // devuelve vacío si la guía no existe, para que el controlador responda 404
    // en vez de crear una fila nueva sin querer
    public Optional<Guia> actualizar(Integer id, Guia cambios) {
        return repositorio.findById(id).map(actual -> {
            actual.setTitulo(cambios.getTitulo());
            actual.setContenido(cambios.getContenido());
            actual.setCategoria(cambios.getCategoria());
            return repositorio.save(actual);
        });
    }

    public boolean borrar(Integer id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        repositorio.deleteById(id);
        return true;
    }
}
