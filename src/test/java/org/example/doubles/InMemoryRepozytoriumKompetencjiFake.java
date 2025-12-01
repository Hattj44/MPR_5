package org.example.doubles;

import org.example.model.Pracownik;
import org.example.ports.Logowanie;
import org.example.ports.RepozytoriumKompetencji;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Fake dla interfejsu RepozytoriumKompetencji.
 *
 * Cel: Zapewnienie uproszczonej, ale DZIĄŁAJĄCEJ implementacji repozytorium.
 * Przechowuje dane w pamięci (HashMap) zamiast łączyć się z zewnętrznym systemem.

 * Zachowanie: Zawiera rzeczywistą logikę sprawdzania kompetencji (operacje na zbiorach),
 * co pozwala na testowanie logiki SystemuPrzydzielaniaZadan, która zależy od wyniku tej logiki.
 */
public class InMemoryRepozytoriumKompetencjiFake implements RepozytoriumKompetencji {
    private final Map<String, Set<String>> kompetencjePracownikow = new HashMap<>();

    public InMemoryRepozytoriumKompetencjiFake(Map<String, Set<String>> danePoczatkowe) {
        this.kompetencjePracownikow.putAll(danePoczatkowe);
    }

    @Override
    public Set<String> pobierzKompetencje(Pracownik pracownik) {
        return kompetencjePracownikow.getOrDefault(pracownik.getAdresEmail(), Collections.emptySet());
    }

    @Override
    public boolean posiadaWymaganeKompetencje(Pracownik pracownik, Set<String> wymaganeUmiejetnosci) {
        Set<String> posiadane = pobierzKompetencje(pracownik);
        // Prawdziwa logika domenowa sprawdzająca zbiory
        return posiadane.containsAll(wymaganeUmiejetnosci);
    }
}
