package ar.uba.fi.ingsoft1.todo_template.teams;

import org.springframework.web.multipart.MultipartFile;


public record TeamUpdateDTO(
    MultipartFile logo,
    String principalColor,
    String secondaryColor,
    Integer ranking) {
    
}
