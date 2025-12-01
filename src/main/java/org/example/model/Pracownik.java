package org.example.model;

import java.time.LocalDate;
import java.util.Objects;

public class Pracownik {
    private String imieNazwisko;
    private String adresEmail;
    private String nazwaFirmy;
    private Stanowisko stanowiskoSluzbowe;
    private double wynagrodzenie;
    private LocalDate dataZatrudnienia;


    public Pracownik(String imieNazwisko, String adresEmail, String nazwaFirmy, Stanowisko stanowiskoSluzbowe, double wynagrodzenie, LocalDate dataZatrudnienia) {
        this.imieNazwisko = imieNazwisko;
        this.adresEmail = adresEmail;
        this.nazwaFirmy = nazwaFirmy;
        this.stanowiskoSluzbowe = stanowiskoSluzbowe;
        this.wynagrodzenie = wynagrodzenie;
        this.dataZatrudnienia = dataZatrudnienia;
    }

    public String getImieNazwisko() {
        return imieNazwisko;
    }
    public void setImieNazwisko(String imieNazwisko) {
        this.imieNazwisko = imieNazwisko;
    }

    public String getAdresEmail() {
        return adresEmail;
    }

    public String getNazwaFirmy() {
        return nazwaFirmy;
    }

    public Stanowisko getStanowiskoSluzbowe() {
        return stanowiskoSluzbowe;
    }

    public void setStanowiskoSluzbowe( Stanowisko stanowiskoSluzbowe) {
        this.stanowiskoSluzbowe =  stanowiskoSluzbowe;
    }

    public double getWynagrodzenie() {
        return wynagrodzenie;
    }
    public void setWynagrodzenie(double wynagrodzenie) {
        this.wynagrodzenie = wynagrodzenie;
    }

    public LocalDate getDataZatrudnienia() {
        return dataZatrudnienia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pracownik pracownik = (Pracownik) o;
        return Objects.equals(adresEmail, pracownik.adresEmail);
    }

    @Override
    public int hashCode() {
        return Objects.hash(adresEmail);
    }

    @Override
    public String toString() {
        return "Pracownik{" +
                "imieNazwisko='" + imieNazwisko + '\'' +
                ", adresEmail='" + adresEmail + '\'' +
                ", nazwaFirmy='" + nazwaFirmy + '\'' +
                ", stanowiskoSluzbowe=" + stanowiskoSluzbowe +
                ", wysokoscWynagrodzenia=" + wynagrodzenie +
                '}';
    }

}
