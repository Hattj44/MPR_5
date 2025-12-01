package org.example.doubles;

import org.example.model.Pracownik;
import org.example.ports.FormatterDanych;
import org.example.ports.Logowanie;

import java.util.List;

/**
 * Stub dla interfejsu FormatterDanych.

 * Cel: Eliminacja rzeczywistej, złożonej logiki formatowania danych (CSV/JSON)
 * w testach SystemuEksportuDanychPracownikow.

 * Zachowanie: Zawsze zwraca ten sam, predefiniowany ciąg znaków, niezależnie od listy Pracowników.
 */
public class FormatterDanychStub implements FormatterDanych {
    private final String sformatowanyString;

    public FormatterDanychStub(String sformatowanyString) {
        this.sformatowanyString = sformatowanyString;
    }

    @Override
    public String formatuj(List<Pracownik> pracownicy, String format) {
        return sformatowanyString;
    }
}
