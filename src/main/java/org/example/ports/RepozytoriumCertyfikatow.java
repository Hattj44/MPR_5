package org.example.ports;

import org.example.model.Certyfikat;

import java.util.List;

public interface RepozytoriumCertyfikatow {
    List<Certyfikat> znajdzWygasajaceWCiagu(int dni);
}
