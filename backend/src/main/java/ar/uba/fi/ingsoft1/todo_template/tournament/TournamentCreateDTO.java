package ar.uba.fi.ingsoft1.todo_template.tournament;

import java.sql.Date;

import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TournamentCreateDTO(
        @NotBlank String name,
        @NotNull Date startDate,
        @NotNull TournamentFormat format,
        @NotNull Integer maxTeams,
        Date endDate,
        String description,
        String rewards,
        Float registrationFee
        ) {
    public Tournament asTournament(User user){
        return Tournament.builder()
            .name(name)
            .startDate(startDate)
            .endDate(endDate)
            .format(format)
            .maxTeams(maxTeams)
            .description(description)
            .rewards(rewards)
            .registrationFee(registrationFee)
            .organizer(user)
            .build();
    }
}
