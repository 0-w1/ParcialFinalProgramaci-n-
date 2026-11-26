package com.nominalibre.modelo;

import java.time.LocalDate;

public interface Bonificable {
    double calcularBono(LocalDate fechaLiquidacion, double pago);
}
