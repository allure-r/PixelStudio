package com.pixelstudio.servicio;

import java.util.List;

import com.pixelstudio.modelo.Diseno;
import com.pixelstudio.persistencia.DisenoDAO;
import com.pixelstudio.excepciones.DisenoException;
import com.pixelstudio.util.ValidadorDatos;

public class ServicioDiseno {
    private final DisenoDAO disenoDAO;

    public ServicioDiseno() throws DisenoException {
        disenoDAO = new DisenoDAO();
    }
    
    public boolean guardarDiseno(int proyectoId, String nombre, String datos) throws DisenoException {
        if (!ValidadorDatos.esIdentificadorValido(proyectoId)) {
            throw new DisenoException("El proyecto seleccionado no es válido.");
        }
        if (!ValidadorDatos.esTextoValido(nombre)) {
            throw new DisenoException("Debes ingresar un nombre para el diseño.");
        }
        if (!ValidadorDatos.esContenidoValido(datos)) {
            throw new DisenoException("No hay datos del dibujo para guardar.");
        }
        boolean guardado = disenoDAO.guardar(proyectoId, nombre.trim(), datos);
        if (!guardado) {
            throw new DisenoException("No se pudo guardar el diseño. Verifica que el proyecto exista.");
        }
        return true;
    }
    
    public List<Diseno> obtenerDisenosPorProyecto(int proyectoId) throws DisenoException {
        if (!ValidadorDatos.esIdentificadorValido(proyectoId)) {
            throw new DisenoException("El identificador del proyecto no es válido.");
        }
        return disenoDAO.listarPorProyecto(proyectoId);
    }
    
    public Diseno obtenerDisenoPorId(int disenoId) throws DisenoException {
        if (!ValidadorDatos.esIdentificadorValido(disenoId)) {
            throw new DisenoException("El identificador del diseño no es válido.");
        }
        return disenoDAO.buscarPorId(disenoId);
    }
    
    public String obtenerDiseno(int proyectoId) throws DisenoException {
        List<Diseno> disenos = obtenerDisenosPorProyecto(proyectoId);
        if (disenos.isEmpty()) {
            return null;
        }
        return disenos.get(0).getDatos();
    }

    public boolean eliminarDiseno(int disenoId) throws DisenoException {
        if (!ValidadorDatos.esIdentificadorValido(disenoId)) {
            throw new DisenoException("El identificador del diseño no es válido.");
        }
        boolean eliminado = disenoDAO.eliminar(disenoId);
        if (!eliminado) {
            throw new DisenoException("No se encontró el diseño o no se pudo eliminar.");
        }
        return true;
    }
}