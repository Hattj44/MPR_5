package org.example.doubles;

import org.example.model.Certyfikat;
import org.example.ports.Logowanie;
import org.example.ports.RepozytoriumCertyfikatow;

import java.util.List;

/**
 * Stub dla interfejsu RepozytoriumCertyfikatow.

 * Cel: Zwrócenie ustalonej listy obiektów Certyfikat, które mają wygasać.
 * Pozwala to na przetestowanie, czy SystemPrzypomnienOSzkoleniach generuje
 * i wysyła komunikaty dla tej predefiniowanej listy.

 * Zachowanie: Zawsze zwraca skonfigurowaną listę, ignorując parametr 'dni'.
 */
public class RepozytoriumCertyfikatowStub implements RepozytoriumCertyfikatow {
    private final List<Certyfikat> wygasajace;

    public RepozytoriumCertyfikatowStub(List<Certyfikat> certyfikaty) {
        this.wygasajace = certyfikaty;
    }

    @Override
    public List<Certyfikat> znajdzWygasajaceWCiagu(int dni) {
        return wygasajace;
    }
}
