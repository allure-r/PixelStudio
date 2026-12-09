package com.pixelstudio.servicio;

import java.util.List;

import com.pixelstudio.modelo.Proyecto;
import com.pixelstudio.persistencia.ProyectoDAO;
import com.pixelstudio.excepciones.ProyectoException;
import com.pixelstudio.util.ValidadorDatos;

public class ServicioProyecto {
    private final ProyectoDAO proyectoDAO;

    public ServicioProyecto() {
        proyectoDAO = new ProyectoDAO();
    }

    public boolean crearProyecto(String nombre, String descripcion) throws ProyectoException {
        if (!ValidadorDatos.esTextoValido(nombre)) {
            throw new ProyectoException("Debes ingresar un nombre para el proyecto.");
        }
        Proyecto proyecto = new Proyecto(nombre.trim(), descripcion == null ? "" : descripcion.trim());
        boolean creado = proyectoDAO.guardar(proyecto);
        if (!creado) {
            throw new ProyectoException("No se pudo crear el proyecto.");
        }
        return true;
    }

    public List<Proyecto> obtenerProyectos() throws ProyectoException {
        return proyectoDAO.listar();
    }

    public Proyecto buscarProyecto(int id) throws ProyectoException {
        if (!ValidadorDatos.esIdentificadorValido(id)) {
            throw new ProyectoException("El identificador del proyecto no es válido.");
        }
        return proyectoDAO.buscarPorId(id);
    }

    public boolean actualizarProyecto(int id, String nombre, String descripcion) throws ProyectoException {
        if (!ValidadorDatos.esIdentificadorValido(id)) {
            throw new ProyectoException("El identificador del proyecto no es válido.");
        }
        if (!ValidadorDatos.esTextoValido(nombre)) {
            throw new ProyectoException("El nombre del proyecto no puede estar vacío.");
        }
        Proyecto proyecto = new Proyecto(id, nombre.trim(), descripcion == null ? "" : descripcion.trim(), null);
        boolean actualizado = proyectoDAO.actualizar(proyecto);
        if (!actualizado) {
            throw new ProyectoException("No se pudo actualizar el proyecto. Verifica que exista.");
        }
        return true;
    }

    public boolean eliminarProyecto(int id) throws ProyectoException {
        if (!ValidadorDatos.esIdentificadorValido(id)) {
            throw new ProyectoException("El identificador del proyecto no es válido.");
        }
        boolean eliminado = proyectoDAO.eliminar(id);
        if (!eliminado) {
            throw new ProyectoException("No se pudo eliminar el proyecto. Verifica que exista.");
        }
        return true;
    }
}