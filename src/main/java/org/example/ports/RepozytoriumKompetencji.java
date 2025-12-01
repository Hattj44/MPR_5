package org.example.ports;

import org.example.model.Pracownik;

import java.util.Set;

public interface RepozytoriumKompetencji {
    Set<String> pobierzKompetencje(Pracownik pracownik);
    boolean posiadaWymaganeKompetencje(Pracownik pracownik, Set<String> wymaganeUmiejetnosci);
}
