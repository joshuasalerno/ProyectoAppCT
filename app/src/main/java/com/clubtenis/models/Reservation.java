package com.clubtenis.models;

/**
 * Modelo de reserva de instalación deportiva.
 */
public class Reservation {

    private int id;
    private int userId;
    private String username;
    private String sport;
    private int court;           // número de pista/calle (1-based)
    private String reservationDate; // formato yyyy-MM-dd
    private String reservationHour; // formato HH:00
    private String createdAt;

    public Reservation() {}

    public Reservation(int userId, String username, String sport, int court,
                       String reservationDate, String reservationHour, String createdAt) {
        this.userId = userId;
        this.username = username;
        this.sport = sport;
        this.court = court;
        this.reservationDate = reservationDate;
        this.reservationHour = reservationHour;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public int getCourt() { return court; }
    public void setCourt(int court) { this.court = court; }

    public String getReservationDate() { return reservationDate; }
    public void setReservationDate(String reservationDate) { this.reservationDate = reservationDate; }

    public String getReservationHour() { return reservationHour; }
    public void setReservationHour(String reservationHour) { this.reservationHour = reservationHour; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
