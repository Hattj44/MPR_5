package org.example.model;

import java.time.LocalDate;
import java.util.Objects;

public class Certyfikat {
    private final Pracownik pracownik;
    private final String nazwaSzkolenia;
    private final LocalDate dataWaznosci;

    public Certyfikat(Pracownik pracownik, String nazwaSzkolenia, LocalDate dataWaznosci) {
        this.pracownik = pracownik;
        this.nazwaSzkolenia = nazwaSzkolenia;
        this.dataWaznosci = dataWaznosci;
    }

    public Pracownik getPracownik() {
        return pracownik;
    }

    public String getNazwaSzkolenia() {
        return nazwaSzkolenia;
    }

    public LocalDate getDataWaznosci() {
        return dataWaznosci;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Certyfikat that = (Certyfikat) o;
        return Objects.equals(pracownik, that.pracownik) && Objects.equals(nazwaSzkolenia, that.nazwaSzkolenia) && Objects.equals(dataWaznosci, that.dataWaznosci);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pracownik, nazwaSzkolenia, dataWaznosci);
    }
}
