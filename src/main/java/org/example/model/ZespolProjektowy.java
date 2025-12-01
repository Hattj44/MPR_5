package org.example.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ZespolProjektowy {
    private String nazwa;
    private int maxLiczba;
    private Set<Stanowisko> wymaganeStanowiska;
    private List<Pracownik> czlonkowie;

    public ZespolProjektowy(String nazwa, int maxLiczba, Set<Stanowisko> wymaganeStanowiska) {
        this.nazwa = nazwa;
        this.maxLiczba = maxLiczba;
        this.wymaganeStanowiska = wymaganeStanowiska;
        this.czlonkowie = new ArrayList<>();
    }

    public boolean dodajCzlona(Pracownik pracownik) {
        return czlonkowie.add(pracownik);
    }

    public String getNazwa() {
        return nazwa;
    }

    public int getMaxLiczba() {
        return maxLiczba;
    }

    public Set<Stanowisko> getWymaganeStanowiska() {
        return wymaganeStanowiska;
    }

    public List<Pracownik> getCzlonkowie() {
        return czlonkowie;
    }


}
