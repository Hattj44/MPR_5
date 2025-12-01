package org.example.ports;

import org.example.model.Pracownik;

public interface SerwisKomunikacji {
    void wyslijPrzypomnienie(Pracownik pracownik, String temat, String tresc);
}
