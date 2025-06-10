package ar.uba.fi.ingsoft1.todo_template.user.refresh_token;

import jakarta.validation.constraints.NotBlank;

public record RefreshDTO(
        @NotBlank String refreshToken
) {}
