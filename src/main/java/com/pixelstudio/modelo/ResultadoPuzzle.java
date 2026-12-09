package com.pixelstudio.modelo;

public class ResultadoPuzzle {
    private final int id;
    private final int movimientos;
    private final int tiempoSegundos;
    private final String dificultad;
    private final String fecha;

    public ResultadoPuzzle(int id, int movimientos, int tiempoSegundos, String dificultad, String fecha) {
        this.id = id;
        this.movimientos = movimientos;
        this.tiempoSegundos = tiempoSegundos;
        this.dificultad = dificultad;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public int getMovimientos() { return movimientos; }
    public int getTiempoSegundos() { return tiempoSegundos; }
    public String getDificultad() { return dificultad; }
    public String getFecha() { return fecha; }
}