package org.example.ports;

import org.example.model.Pracownik;

import java.util.List;

public interface RepozytoriumPracownikow {
    List<Pracownik> pobierzWszystkichPracownikow();
}
