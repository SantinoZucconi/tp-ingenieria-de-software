package ar.uba.fi.ingsoft1.todo_template.field;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/field")
@Tag(name = "Fields")
@AllArgsConstructor
class FieldRestController {

    private final FieldService fieldService;

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get a field by its id")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "404", description = "Field not found", content = @Content)
    FieldResponseDTO Field(@PathVariable @Positive long id)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        return fieldService.getField(id).asResponseDTO();
    }


    @GetMapping(value = "/available", produces = "application/json")
    @Operation(summary = "Get available fields for a given date and time range")
    @ResponseStatus(HttpStatus.OK)
    Page<FieldResponseDTO> getAvailableFields(
        @ParameterObject Pageable pageable,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startHour,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endHour
    ) throws MethodArgumentNotValidException {
        return fieldService.getFieldsByFreeTimes(pageable, date, startHour, endHour).map(Field::asResponseDTO);
    }

    @GetMapping("/{id}/image")
    @Operation(summary = "Get the picture of a field")
    public ResponseEntity<byte[]> getProfilePicture(@PathVariable Long id) throws ItemNotFoundException {
        byte[] logo = fieldService.getFieldImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(logo);
    }


    @GetMapping(value = "/{id}/available")
    @Operation(summary = "Get available times for a field on a specific date")
    @ResponseStatus(HttpStatus.OK)
    public List<LocalTime[]> getAvailableTimes(
            @PathVariable @Positive long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @Positive int duration
    ) throws MethodArgumentNotValidException, ItemNotFoundException {
        return fieldService.getAvailableTimes(id, date, duration);
    }


    @GetMapping
    @Operation(summary = "Get all active fields that match the given criteria")
    @ResponseStatus(HttpStatus.OK)
    Page<FieldResponseDTO> getFields(
            @ParameterObject Pageable pageable,
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) Double priceLowerThan,
            @RequestParam(required = false) Double priceGreaterThan,
            @RequestParam(required = false) Boolean covered,
            @RequestParam(required = false) GrassType grassType,
            @RequestParam(required = false) Boolean ilumination,
            @RequestParam(required = false) Double ratingHigherThan,
            @RequestParam(required = false) Double ratingLowerThan,
            @RequestParam(required = false) Boolean hasOpenMatches
    ) throws MethodArgumentNotValidException {
        return fieldService.getFieldsByCriteria(pageable, zone, priceLowerThan, priceGreaterThan, covered, grassType,
                ilumination, ratingHigherThan, ratingLowerThan, hasOpenMatches).map(Field::asResponseDTO);
    }

    
}
