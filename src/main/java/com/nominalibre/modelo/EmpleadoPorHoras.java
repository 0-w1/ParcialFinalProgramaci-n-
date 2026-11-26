package com.nominalibre.modelo;

import com.nominalibre.excepciones.HorasInvalidasException;
import java.time.LocalDate;
import java.time.Period;

public class EmpleadoPorHoras extends Trabajador implements Bonificable {
    private int horas;
    private double valorHora;
    public EmpleadoPorHoras(String doc,String nombre,LocalDate ingreso,int horas,double valorHora) throws HorasInvalidasException {
        super(doc,nombre,ingreso); setHoras(horas); setValorHora(valorHora);
    }
    public void setHoras(int h) throws HorasInvalidasException {
        if(h<0 || h>300) throw new HorasInvalidasException("Las horas deben estar entre 0 y 300.");
        horas=h;
    }
    public void setValorHora(double v) throws HorasInvalidasException {
        if(v<=0) throw new HorasInvalidasException("El valor de la hora debe ser mayor que cero.");
        valorHora=v;
    }
    public int getHoras(){return horas;}
    public double getValorHora(){return valorHora;}
    public String getTipo(){return "POR HORAS";}
    public double calcularPago(){return Math.min(horas,160)*valorHora + Math.max(0,horas-160)*valorHora*1.25;}
    public double calcularBono(LocalDate fecha,double pago){
        int años=Math.max(0,Period.between(getFechaIngreso(),fecha).getYears());
        return pago*Math.min(años,10)*0.01;
    }
    public String getDetalle(){return "Horas: "+horas+"; valor hora: "+valorHora;}
}
