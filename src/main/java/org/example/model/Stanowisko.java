package org.example.model;

public enum Stanowisko {
    PREZES(25000, 5),
    WICEPREZES(18000, 4),
    MANAGER(12000, 3),
    PROGRAMISTA(8000, 2),
    STAZYSTA(3000, 1);

    private final double bazowaPensja;
    private final int poziomHierarchii;

    Stanowisko(double bazowaPensja, int poziomHierarchii) {
        this.bazowaPensja = bazowaPensja;
        this.poziomHierarchii = poziomHierarchii;
    }

    public double getBazowaPensja() {
        return bazowaPensja;
    }

    public int getPoziomHierarchii() {
        return poziomHierarchii;
    }
}