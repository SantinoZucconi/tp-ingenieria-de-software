package ar.uba.fi.ingsoft1.todo_template.match;

public record OpenMatchResponseDTO(
    Long id,
    String fieldName,
    String fieldZone,
    String fieldAddress,
    String date,
    String startHour,
    int maxPlayers,
    int currentPlayers
) {

}
