package com.nominalibre.modelo;

import com.nominalibre.excepciones.SalarioInvalidoException;
import java.time.LocalDate;

public class Contratista extends Trabajador {
    private double valorContrato;
    public Contratista(String doc,String nombre,LocalDate ingreso,double valor) throws SalarioInvalidoException {
        super(doc,nombre,ingreso); setValorContrato(valor);
    }
    public void setValorContrato(double v) throws SalarioInvalidoException {
        if(v<1_400_000) throw new SalarioInvalidoException("El contrato no puede ser menor a $1.400.000.");
        valorContrato=v;
    }
    public double getValorContrato(){return valorContrato;}
    public String getTipo(){return "CONTRATISTA";}
    public double calcularPago(){return valorContrato*0.89;}
    public String getDetalle(){return "Contrato: "+valorContrato+" (retención 11%)";}
}
