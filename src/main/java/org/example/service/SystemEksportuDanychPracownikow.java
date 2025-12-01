package org.example.service;

import org.example.model.Pracownik;
import org.example.ports.FormatterDanych;
import org.example.ports.RepozytoriumPracownikow;
import org.example.ports.SystemPlikow;

import java.util.List;

public class SystemEksportuDanychPracownikow {
    private final RepozytoriumPracownikow repozytorium;
    private final FormatterDanych formatter;
    private final SystemPlikow systemPlikow;

    public SystemEksportuDanychPracownikow(RepozytoriumPracownikow repozytorium, FormatterDanych formatter,
                                           SystemPlikow systemPlikow) {
        this.repozytorium = repozytorium;
        this.formatter = formatter;
        this.systemPlikow = systemPlikow;
    }

    public void eksportuj(String sciezka, String format) {
        List<Pracownik> pracownicy = repozytorium.pobierzWszystkichPracownikow();
        String sformatowaneDane = formatter.formatuj(pracownicy, format);

        systemPlikow.zapiszDoPliku(sciezka, sformatowaneDane, "OVERWRITE");
    }
}
