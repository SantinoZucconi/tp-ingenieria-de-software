package ar.uba.fi.ingsoft1.todo_template.user;

public record UserResponseDTO (
    Long id,
    String name,
    String lastname,
    String email,
    String profilePictureUrl,
    Integer age,
    Gender gender,
    String zone
) {
    
}
