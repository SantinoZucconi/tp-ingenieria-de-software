package ar.uba.fi.ingsoft1.todo_template.field;

import java.io.IOException;
import java.time.LocalTime;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonFormat;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Size;

public record FieldCreateDTO(
        @NotBlank @Size(max = 100) String name,
        @NotBlank String zone,
        @NotBlank String address,
        @NotNull GrassType grass,
        @NotNull double pricePerHour,
        @JsonFormat(pattern = "HH:mm")
        @NotNull LocalTime openingTime,
        @JsonFormat(pattern = "HH:mm")
        @NotNull LocalTime closingTime,
        MultipartFile image,
        boolean ilumination,
        boolean covered
) {
    public Field asField(User user) throws ItemNotFoundException {
        byte[] pic = null;
        if (image != null && !image.isEmpty()) {
            try {
                pic = image().getBytes();
            } catch (IOException e) {
                throw new ItemNotFoundException("Image could not be processed");
            }
        }
        return Field.builder()
                .name(name)
                .zone(zone)
                .address(address)
                .grass(grass)
                .pricePerHour(pricePerHour)
                .image(pic)
                .ilumination(ilumination)
                .owner(user)
                .covered(covered)
                .openingTime(openingTime)
                .closingTime(closingTime)
                .build();
    }
}
