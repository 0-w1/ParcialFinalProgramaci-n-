package com.nominalibre;

import com.nominalibre.persistencia.Database;
import com.nominalibre.vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Database.inicializar();
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
