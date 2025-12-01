package org.example.ports;

import org.example.model.Pracownik;

import java.util.List;

public interface FormatterDanych {
    String formatuj(List<Pracownik> pracownicy, String format);
}
