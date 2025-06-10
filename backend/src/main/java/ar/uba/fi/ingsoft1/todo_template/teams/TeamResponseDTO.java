package ar.uba.fi.ingsoft1.todo_template.teams;

import java.util.Set;


import ar.uba.fi.ingsoft1.todo_template.user.UserResponseDTO;

public record TeamResponseDTO(
    String name,
    String logoUrl,
    Integer ranking,
    String principalColor,
    String secondaryColor,
    Set<UserResponseDTO> members
) {

} 
