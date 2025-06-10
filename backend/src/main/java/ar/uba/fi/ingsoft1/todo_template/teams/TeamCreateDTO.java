package ar.uba.fi.ingsoft1.todo_template.teams;

import java.io.IOException;
import java.util.HashSet;

import org.springframework.web.multipart.MultipartFile;

import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.validation.constraints.NotBlank;

public record TeamCreateDTO(
    @NotBlank String name,
    MultipartFile logo,
    String principalColor,
    String secondaryColor,
    Integer ranking
) {
    public Team asTeam(User user) throws IOException {
        HashSet<User> users = new HashSet<>();
        users.add(user);
        return Team.builder()
                .name(name)
                .logo(logo != null && !logo.isEmpty() ? logo.getBytes() : null)
                .ranking(ranking)
                .principalColor(principalColor)
                .secondaryColor(secondaryColor)
                .captain(user)
                .members(users)
                .build();
    }
}
