package ar.uba.fi.ingsoft1.todo_template.field;

import java.io.IOException;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.web.multipart.MultipartFile;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FieldMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "rating", ignore = true)
    Field toField(FieldUpdateDTO fieldUpdateDTO, @MappingTarget Field field);

     default byte[] map(MultipartFile file) {
        try {
            return file != null ? file.getBytes() : null;
        } catch (IOException e) {
            throw new RuntimeException("Error converting MultipartFile to byte[]", e);
        }
    }
}
