package com.nominalibre.patron;

import com.nominalibre.modelo.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Liquidador {
    private final List<ObservadorPago> observadores=new ArrayList<>();
    public void agregarObservador(ObservadorPago o){if(!observadores.contains(o))observadores.add(o);}
    public void quitarObservador(ObservadorPago o){observadores.remove(o);}
    public Pago liquidar(Trabajador t,String mes,LocalDate fecha){
        double base=t.calcularPago();
        double bono=t.calcularBono(fecha,base);
        Pago p=new Pago(0,t.getDocumento(),mes,fecha,base,bono,base+bono);
        for(ObservadorPago o:observadores)o.actualizar(p);
        return p;
    }
}
