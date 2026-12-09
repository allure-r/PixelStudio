package com.pixelstudio.controlador;

import java.util.List;

import com.pixelstudio.excepciones.DisenoException;
import com.pixelstudio.modelo.Diseno;
import com.pixelstudio.servicio.ServicioDiseno;

public class ControladorDisenos {
    private ServicioDiseno servicio;
    private DisenoException errorInicial;

    public ControladorDisenos() {
        try {
            servicio = new ServicioDiseno();
        } catch (DisenoException e) {
            errorInicial = e;
        }
    }

    private ServicioDiseno servicio() throws DisenoException {
        if (servicio == null) {
            throw new DisenoException("El módulo de diseños no está disponible: " + (errorInicial == null ? "" : errorInicial.getMessage()), errorInicial);
        }
        return servicio;
    }

    public boolean guardar(int proyectoId, String nombre, String datos) throws DisenoException {
        return servicio().guardarDiseno(proyectoId, nombre, datos);
    }

    public List<Diseno> listarPorProyecto(int proyectoId) throws DisenoException {
        return servicio().obtenerDisenosPorProyecto(proyectoId);
    }

    public Diseno obtener(int disenoId) throws DisenoException {
        return servicio().obtenerDisenoPorId(disenoId);
    }

    public boolean eliminar(int disenoId) throws DisenoException {
        return servicio().eliminarDiseno(disenoId);
    }
}