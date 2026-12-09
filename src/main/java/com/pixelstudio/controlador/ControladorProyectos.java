package com.pixelstudio.controlador;

import java.util.List;

import com.pixelstudio.excepciones.ProyectoException;
import com.pixelstudio.modelo.Proyecto;
import com.pixelstudio.servicio.ServicioProyecto;

public class ControladorProyectos {
    private final ServicioProyecto servicio;

    public ControladorProyectos(ServicioProyecto servicio) {
        this.servicio = servicio;
    }

    public boolean crearProyecto(String nombre, String descripcion) throws ProyectoException {
        return servicio.crearProyecto(nombre, descripcion);
    }

    public List<Proyecto> obtenerProyectos() throws ProyectoException {
        return servicio.obtenerProyectos();
    }

    public boolean actualizarProyecto(int id, String nombre, String descripcion) throws ProyectoException {
        return servicio.actualizarProyecto(id, nombre, descripcion);
    }

    public boolean eliminarProyecto(int id) throws ProyectoException {
        return servicio.eliminarProyecto(id);
    }
}