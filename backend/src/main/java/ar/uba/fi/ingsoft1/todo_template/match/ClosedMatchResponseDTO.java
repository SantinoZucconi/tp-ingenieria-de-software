package ar.uba.fi.ingsoft1.todo_template.match;


public record ClosedMatchResponseDTO(
    String date,
    String startHour,
    String fieldName,
    String fieldZone,
    String fieldAddress,
    String result,
    String team1,
    String team2
) {
}
