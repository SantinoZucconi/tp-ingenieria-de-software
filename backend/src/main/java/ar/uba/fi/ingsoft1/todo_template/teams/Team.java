package ar.uba.fi.ingsoft1.todo_template.teams;

import ar.uba.fi.ingsoft1.todo_template.match.ClosedMatch;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity(name = "team")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {
    @Id
    private String name;

    @Lob
    @Column
    private byte[] logo;

    @Column
    private int ranking;

    @Column
    private String principalColor;

    @Column
    private String secondaryColor;

    @OneToMany(mappedBy = "team1")
    private List<ClosedMatch> matchesAsTeam1;

    @OneToMany(mappedBy = "team2")
    private List<ClosedMatch> matchesAsTeam2;

    @ManyToOne
    private User captain;

    @ManyToMany
    @JoinTable(
        name = "team_user",
        joinColumns = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "member_id")
    )
    private Set<User> members;

    public TeamResponseDTO asResponseDTO() {
        return new TeamResponseDTO(
            this.name,
            "https://localhost:8000/teams/" + this.name + "/logo",
            this.ranking,
            this.principalColor,
            this.secondaryColor,
            this.members.stream().map(User::asResponseDTO).collect((Collectors.toSet()))
        );
    }
}
