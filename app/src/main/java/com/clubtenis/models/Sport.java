package com.clubtenis.models;

/**
 * Modelo de deporte disponible en el club.
 */
public class Sport {

    private String name;
    private int courtCount;
    private String courtLabel; // "Pista" o "Calle"

    public Sport(String name, int courtCount, String courtLabel) {
        this.name = name;
        this.courtCount = courtCount;
        this.courtLabel = courtLabel;
    }

    public String getName() { return name; }
    public int getCourtCount() { return courtCount; }
    public String getCourtLabel() { return courtLabel; }

    /**
     * Devuelve el nombre de la instalación para la columna dada (1-based).
     */
    public String getCourtName(int number) {
        return courtLabel + " " + number;
    }
}
