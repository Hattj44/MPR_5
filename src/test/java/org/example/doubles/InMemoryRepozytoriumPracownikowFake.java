package org.example.doubles;

import org.example.model.Pracownik;
import org.example.ports.Logowanie;
import org.example.ports.RepozytoriumPracownikow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Fake dla interfejsu RepozytoriumPracownikow.

 * Cel: Uproszczona implementacja repozytorium dla SystemuEksportuDanychPracownikow.

 * Zachowanie: Przechowuje listę Pracowników w wewnętrznej liście (w pamięci),
 * co imituje pobieranie danych z bazy, ale jest szybkie i nie wymaga infrastruktury.
 */
public class InMemoryRepozytoriumPracownikowFake implements RepozytoriumPracownikow {
    private final List<Pracownik> pracownicy = new ArrayList<>();

    public InMemoryRepozytoriumPracownikowFake(List<Pracownik> lista) {
        this.pracownicy.addAll(lista);
    }

    @Override
    public List<Pracownik> pobierzWszystkichPracownikow() {
        return Collections.unmodifiableList(pracownicy);
    }
}
