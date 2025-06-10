package ar.uba.fi.ingsoft1.todo_template.match;

import ar.uba.fi.ingsoft1.todo_template.field.Field;
import ar.uba.fi.ingsoft1.todo_template.teams.Team;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity(name = "closed_matches")
@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
public class ClosedMatch extends Match {
    
    @ManyToOne
    @JoinColumn(name = "team_1", referencedColumnName = "name")
    private Team team1;

    @ManyToOne
    @JoinColumn(name = "team_2", referencedColumnName = "name")
    private Team team2;


    // public boolean isPlayer(String playerId) {
    //     return team1.isPlayer(playerId) ||
    //             team2.isPlayer(playerId);
    // }
    
    public ClosedMatchResponseDTO asResponseDTO() {
        Field field = this.getReservation().getField();
        String result = this.getTeam1Score() + "-" + this.getTeam2Score();
        return new ClosedMatchResponseDTO(this.getDate().toString(),this.getStartHour().toString(), field.getName(), field.getZone(), field.getAddress(), result,
                this.team1.getName(), this.team2.getName());
    }
}
