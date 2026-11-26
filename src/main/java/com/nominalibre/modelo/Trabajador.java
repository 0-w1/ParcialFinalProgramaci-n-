package com.nominalibre.modelo;

import java.time.LocalDate;

public abstract class Trabajador {
    private String documento;
    private String nombre;
    private LocalDate fechaIngreso;

    protected Trabajador(String documento, String nombre, LocalDate fechaIngreso) {
        this.documento = documento; this.nombre = nombre; this.fechaIngreso = fechaIngreso;
    }
    public String getDocumento() { return documento; }
    public String getNombre() { return nombre; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public abstract String getTipo();
    public abstract double calcularPago();
    public double calcularBono(LocalDate fecha) { return 0; }
    public double calcularBono(LocalDate fecha, double pago) { return 0; }
    public String getDetalle() { return ""; }
}
