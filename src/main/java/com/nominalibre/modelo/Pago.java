package com.nominalibre.modelo;

import java.time.LocalDate;

public class Pago {
    private int id; private String documento; private String mes; private LocalDate fecha;
    private double pago; private double bono; private double total;
    public Pago(int id,String documento,String mes,LocalDate fecha,double pago,double bono,double total){
        this.id=id;this.documento=documento;this.mes=mes;this.fecha=fecha;this.pago=pago;this.bono=bono;this.total=total;
    }
    public int getId(){return id;} public String getDocumento(){return documento;} public String getMes(){return mes;}
    public LocalDate getFecha(){return fecha;} public double getPago(){return pago;} public double getBono(){return bono;} public double getTotal(){return total;}
}
