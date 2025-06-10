package ar.uba.fi.ingsoft1.todo_template.match;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import ar.uba.fi.ingsoft1.todo_template.field.Field;
import ar.uba.fi.ingsoft1.todo_template.field.Reservation;
import ar.uba.fi.ingsoft1.todo_template.teams.Team;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClosedMatchCreateDTO(
        @NotNull Long field,
        @NotBlank String team_1,
        @NotBlank String team2,
        @NotNull LocalDate date,
        @JsonFormat(pattern = "HH:mm") @NotNull LocalTime startHour,
        @JsonFormat(pattern = "HH:mm") @NotNull LocalTime endHour
) {
    public ClosedMatch asClosedMatch(User user, Field field, Team team1, Team team2) {
        ClosedMatch closedMatch = new ClosedMatch(team1, team2);
        closedMatch.setOrganizer(user);
        Reservation reservation = new Reservation(date, startHour, endHour);
        reservation.setField(field);
        closedMatch.setReservation(reservation);
        return closedMatch;
    }
}
