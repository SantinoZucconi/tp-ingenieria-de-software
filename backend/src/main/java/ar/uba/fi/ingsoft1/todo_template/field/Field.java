package ar.uba.fi.ingsoft1.todo_template.field;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "field")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Field {

    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "field", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String zone;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private GrassType grass;

    @Column(nullable = false)
    private boolean ilumination;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(nullable = false)
    private double pricePerHour;

    @Lob
    private byte[] image;

    @Column
    @Builder.Default
    private double rating = 0.0;

    @Column
    private boolean covered;

    @Column
    private LocalTime openingTime;

    @Column
    private LocalTime closingTime;


    public FieldResponseDTO asResponseDTO() {
        return new FieldResponseDTO(
                this.id,
                this.name,
                this.zone,
                this.address,
                this.grass,
                this.ilumination,
                this.pricePerHour,
                this.rating,
                "https://localhost:8000/field/" + this.id + "/image"
        );
    }

    public boolean isIluminated() {
        return ilumination;
    }
    
    public String getAddress() {
        return this.address;
    }

    public String getZone() {
        return this.zone;
    }
    

    public void checkAvailability(Reservation reservedTimes) {
        if (reservedTimes.getStartHour().compareTo(openingTime) < 0 ||
            reservedTimes.getEndHour().compareTo(closingTime) > 0) {
            throw new IllegalArgumentException("The reserved times are outside the field's opening hours.");
        }
        if (isReserved(reservedTimes)) {
            throw new IllegalArgumentException("The time range is already reserved.");
        }
    }

    public void removeGame(Reservation reservedTimes) {
        if (!this.reservations.remove(reservedTimes)) {
            throw new IllegalArgumentException("The reservetion does not exist in the reserved times.");
        }
    }

    public boolean hasFutureReservations() {
        LocalDate today = LocalDate.now();
        for (Reservation reserved : reservations) {
            if (reserved.getDate().isAfter(today)) {
                return true;
            }
        }
        return false;
    }

    private boolean isReserved(Reservation Reservation) {
        for (Reservation reserved : reservations) {
            if (reserved.overlaps(Reservation)) {
                return true;
            }
        }
        return false;
    }

    public List<LocalTime[]> getAvailableTimes(LocalDate date, List<Reservation> reservationsToday, Duration duration) {
        List<LocalTime[]> availableTimes = new ArrayList<>();
        LocalTime currentTime = openingTime;

        while (currentTime.plus(duration).compareTo(closingTime) <= 0) {
            Reservation newReservation = new Reservation(date, currentTime, currentTime.plus(duration));

            boolean isAvailable = true;
            for (Reservation reservation : reservationsToday) {
                if (reservation.overlaps(newReservation)) {
                    isAvailable = false;
                    break;
                }
            }
            if (isAvailable) {
                availableTimes.add(new LocalTime[] { currentTime, currentTime.plus(duration) });
            }
            currentTime = currentTime.plus(duration);
            
        }

        return availableTimes;
    }

}
