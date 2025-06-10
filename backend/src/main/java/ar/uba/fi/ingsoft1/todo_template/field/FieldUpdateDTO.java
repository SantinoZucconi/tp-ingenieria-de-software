package ar.uba.fi.ingsoft1.todo_template.field;

import java.time.LocalTime;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonFormat;

public record FieldUpdateDTO(
        String name,
        String zone,
        String address,
        GrassType grass,
        boolean ilumination,
        boolean active,
        MultipartFile image,
        double pricePerHour,
        boolean covered,
        @JsonFormat(pattern = "HH:mm") LocalTime openingTime,
        @JsonFormat(pattern = "HH:mm") LocalTime closingTime
) {
        
} 
