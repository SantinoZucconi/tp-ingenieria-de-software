package ar.uba.fi.ingsoft1.todo_template.tournament;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.ingsoft1.todo_template.teams.Team;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.TeamAlreadyRegisteredException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Tournament {
    @Id
    private String name;

    @Column(nullable = false)
    private Date startDate;

    @Column(nullable = false)
    private TournamentFormat format;

    @Column(nullable = false)
    private Integer maxTeams;

    @Column
    private Date endDate;

    @Column
    private String description;

    @Column
    private String rewards;

    @Column
    private Float registrationFee;

    @Column
    @Builder.Default
    private TournamentStatus status = TournamentStatus.OPEN_FOR_REGISTRATION;

    @ManyToMany
    @JoinTable(
        name = "tournament_team",
        joinColumns = @JoinColumn(name = "tournament_id"),
        inverseJoinColumns = @JoinColumn(name = "team_id")
    )
    @Builder.Default
    private List<Team> teams = new ArrayList();

    @ManyToOne
    @JoinColumn(name = "organizer_id", referencedColumnName = "id")
    private User organizer;

    public void addTeam(Team team) throws TeamAlreadyRegisteredException{
        if (teams.contains(team)) {
            throw new TeamAlreadyRegisteredException();
        }
        teams.add(team);
    }

    public TournamentDTO toDTO(){
        return TournamentDTO.builder()
            .name(name)
            .startDate(startDate)
            .endDate(endDate)
            .format(format)
            .maxTeams(maxTeams)
            .description(description)
            .rewards(rewards)
            .registrationFee(registrationFee)
            .status(status)
            .organizer(organizer.asResponseDTO())
            .build();
    }
}
