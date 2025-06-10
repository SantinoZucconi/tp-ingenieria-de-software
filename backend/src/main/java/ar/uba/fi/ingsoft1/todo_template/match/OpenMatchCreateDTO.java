package ar.uba.fi.ingsoft1.todo_template.match;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;

import com.fasterxml.jackson.annotation.JsonFormat;

import ar.uba.fi.ingsoft1.todo_template.field.Field;
import ar.uba.fi.ingsoft1.todo_template.field.Reservation;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public record OpenMatchCreateDTO(
    @NotNull Long field,
    @NotNull LocalDate date,
    @JsonFormat(pattern = "HH:mm") @NotNull LocalTime startHour,     
    @JsonFormat(pattern = "HH:mm") @NotNull LocalTime endHour,
    @NotNull @Positive int maxPlayers,
    @NotNull @Positive int minPlayers
) {
    public OpenMatch asOpenMatch(User user, Field field) {
        if (minPlayers > maxPlayers) {
            throw new IllegalArgumentException("Minimum players cannot be greater than maximum players");
        }
        HashSet<User> players = new HashSet<>();
        players.add(user);
        OpenMatch openMatch = new OpenMatch(
            minPlayers,
            maxPlayers,
            players
        );
        Reservation reservation = new Reservation(date, startHour, endHour);
        reservation.setField(field);
        openMatch.setReservation(reservation);
        openMatch.setOrganizer(user);
        

        return openMatch;
    }
} 
