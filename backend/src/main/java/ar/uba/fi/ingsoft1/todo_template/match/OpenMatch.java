package ar.uba.fi.ingsoft1.todo_template.match;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import ar.uba.fi.ingsoft1.todo_template.match.exception.AlreadyJoinedException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.AlreadyStartedException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.ConfirmedMatchException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.FullMatchException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.NotJoinedException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity(name = "open_matches")
@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
public class OpenMatch extends Match {
    @Column(name = "min_players", nullable = false)
    private int minPlayers;

    @Column(name = "max_players", nullable = false)
    private int maxPlayers;

    @ManyToMany
    @JoinTable(
        name = "open_match_players",
        joinColumns = @JoinColumn(name = "open_match_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> players = new HashSet<User>();
    
    public OpenMatchResponseDTO asResponseDTO() {
        return new OpenMatchResponseDTO(
                this.getId(),
                this.getReservation().getField().getName(),
                this.getReservation().getField().getZone(),
                this.getReservation().getField().getAddress(),        
                this.getReservation().getDate().toString(),
                this.getReservation().getStartHour().toString(),
                this.maxPlayers,
                players.size());
    }
    
    public void addPlayer(User player) throws AlreadyJoinedException, FullMatchException, AlreadyStartedException {
        if (this.players.contains(player)) {
            throw new AlreadyJoinedException();
        }
        if (this.players.size() >= this.maxPlayers) {
            throw new FullMatchException();
        }
        if (hasStarted()) {
            throw new AlreadyStartedException();
        }
        this.players.add(player);
    }

    public void leave(User player) throws NotJoinedException, AlreadyStartedException, ConfirmedMatchException {
        if (!this.players.contains(player)) {
            throw new NotJoinedException();
        }
        if (this.getOrganizer().equals(player)) {
            throw new IllegalArgumentException("Organizer cannot leave the match");
        }
        if (hasStarted()) {
            throw new AlreadyStartedException();
        }
        if (this.players.size() >= this.minPlayers) {
            throw new ConfirmedMatchException();
        }
        this.players.remove(player);
    }

    public boolean hasStarted() {
        LocalDate nowDate = LocalDate.now();
        LocalTime nowTime = LocalTime.now();
        return nowDate.isAfter(this.getReservation().getDate()) || (nowDate.isEqual(this.getReservation().getDate())
                && this.getReservation().getStartHour().isBefore(nowTime));
    }
}
