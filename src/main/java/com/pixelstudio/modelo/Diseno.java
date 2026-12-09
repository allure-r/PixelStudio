package com.pixelstudio.modelo;

public class Diseno {
    private int id;
    private int proyectoId;
    private String nombre;
    private String datos;
    private String fechaCreacion;

    public Diseno() {
    }

    public Diseno(int id, int proyectoId, String nombre, String datos, String fechaCreacion) {
        this.id = id;
        this.proyectoId = proyectoId;
        this.nombre = nombre;
        this.datos = datos;
        this.fechaCreacion = fechaCreacion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProyectoId() {
        return proyectoId;
    }

    public void setProyectoId(int proyectoId) {
        this.proyectoId = proyectoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDatos() {
        return datos;
    }

    public void setDatos(String datos) {
        this.datos = datos;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public String toString() {
        return nombre;
    }
}