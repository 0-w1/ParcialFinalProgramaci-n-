package com.nominalibre.patron;

import com.nominalibre.modelo.Pago;

public class ContabilidadObserver implements ObservadorPago {
    private double acumuladoSesion=0;
    public void actualizar(Pago pago){acumuladoSesion+=pago.getTotal();}
    public double getAcumuladoSesion(){return acumuladoSesion;}
}
