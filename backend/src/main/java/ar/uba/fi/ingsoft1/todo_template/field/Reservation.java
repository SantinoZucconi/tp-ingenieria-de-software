package ar.uba.fi.ingsoft1.todo_template.field;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import ar.uba.fi.ingsoft1.todo_template.match.Match;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Reservation {
    @Id
    @GeneratedValue
    private Long id;

    private LocalDate date;
    private LocalTime startHour;
    private LocalTime endHour;

    @ManyToOne
    private Field field;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL)
    private Match match;


    public boolean overlaps(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
            
        if (!this.date.equals(reservation.date)) {
            return false;
        }
    
        return this.startHour.isBefore(reservation.endHour) && this.endHour.isAfter(reservation.startHour);
    }


    public Reservation(LocalDate date, LocalTime startHour, LocalTime endHour) {
        this.date = date;
        this.startHour = startHour;
        this.endHour = endHour;
    }

}
