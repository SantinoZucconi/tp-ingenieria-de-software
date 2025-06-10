package ar.uba.fi.ingsoft1.todo_template.user;

import jakarta.validation.constraints.NotNull;

public record TokenDTO(
        @NotNull String role,
        @NotNull String accessToken,
        String refreshToken
) {
}
