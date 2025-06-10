package ar.uba.fi.ingsoft1.todo_template.match;


import java.time.LocalDate;
import java.time.LocalTime;

import ar.uba.fi.ingsoft1.todo_template.field.Field;
import ar.uba.fi.ingsoft1.todo_template.field.Reservation;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class Match {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "organizer_id", referencedColumnName = "id")
    private User organizer;

    @OneToOne(cascade = CascadeType.ALL)
    private Reservation reservation;

    @Column(name = "team_1_score")
    private Integer team1Score;

    @Column(name = "team_2_score")
    private Integer team2Score;
    
    public LocalDate getDate() {
        return reservation.getDate();
    }

    public LocalTime getStartHour() {
        return reservation.getStartHour();
    }

    public LocalTime getEndHour() {
        return reservation.getEndHour();
    }
    
    public Field getField() {
        return reservation.getField();
    }
}
