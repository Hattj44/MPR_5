package org.example.ports;

import org.example.model.Pracownik;

import java.time.LocalDate;
import java.util.List;

public interface KalendarzDostepnosci {
    List<Pracownik> znajdzDostepnych(LocalDate dataOd, LocalDate dataDo, double wymaganyCzasH);
}
