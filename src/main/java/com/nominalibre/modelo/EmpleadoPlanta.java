package com.nominalibre.modelo;

import com.nominalibre.excepciones.SalarioInvalidoException;
import java.time.LocalDate;
import java.time.Period;

public class EmpleadoPlanta extends Trabajador implements Bonificable {
    private double salarioBase;
    public EmpleadoPlanta(String doc, String nombre, LocalDate ingreso, double salario) throws SalarioInvalidoException {
        super(doc,nombre,ingreso); setSalarioBase(salario);
    }
    public void setSalarioBase(double v) throws SalarioInvalidoException {
        if (v < 1_400_000) throw new SalarioInvalidoException("El salario base no puede ser menor a $1.400.000.");
        salarioBase=v;
    }
    public double getSalarioBase(){return salarioBase;}
    public String getTipo(){return "PLANTA";}
    public double calcularPago(){return salarioBase + (salarioBase <= 2_800_000 ? 200_000 : 0);}
    public double calcularBono(LocalDate fecha, double pago){
        int años=Math.max(0,Period.between(getFechaIngreso(),fecha).getYears());
        return pago * Math.min(años,10) * 0.01;
    }
    public String getDetalle(){return "Salario base: "+salarioBase;}
}
