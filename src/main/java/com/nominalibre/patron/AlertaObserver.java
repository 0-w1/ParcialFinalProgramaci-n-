package com.nominalibre.patron;

import com.nominalibre.modelo.Pago;
import javax.swing.JOptionPane;

public class AlertaObserver implements ObservadorPago {
    private boolean activo=true;
    public void setActivo(boolean activo){this.activo=activo;}
    public boolean isActivo(){return activo;}
    public void actualizar(Pago pago){
        if(activo && pago.getTotal()>8_000_000)
            JOptionPane.showMessageDialog(null,"ALERTA: el pago de "+pago.getDocumento()+" supera $8.000.000.\nTotal: "+String.format("$%,.2f",pago.getTotal()));
    }
}
