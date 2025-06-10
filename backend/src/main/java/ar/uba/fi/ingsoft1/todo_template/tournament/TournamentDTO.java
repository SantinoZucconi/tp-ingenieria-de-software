package ar.uba.fi.ingsoft1.todo_template.tournament;

import ar.uba.fi.ingsoft1.todo_template.user.UserResponseDTO;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TournamentDTO {
    private String name;
    private Date startDate;
    private TournamentFormat format;
    private Integer maxTeams;
    private Date endDate;
    private String description;
    private String rewards;
    private Float registrationFee;
    private TournamentStatus status;
    private UserResponseDTO organizer;
}
