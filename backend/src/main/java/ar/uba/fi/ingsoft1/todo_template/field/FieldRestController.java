package ar.uba.fi.ingsoft1.todo_template.field;

import ar.uba.fi.ingsoft1.todo_template.common.UtilService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.InsufficientPermitionException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import ar.uba.fi.ingsoft1.todo_template.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
    private final UserService userService;
    private final UtilService utilService;

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all active fields")
    @ResponseStatus(HttpStatus.OK)
    Page<FieldResponseDTO> getActiveFields(
            @Valid @ParameterObject Pageable pageable
    ) throws MethodArgumentNotValidException {
        return fieldService.getActiveFields(pageable).map(Field::asResponseDTO);
    }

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
    public ResponseEntity<byte[]> getProfilePicture(@PathVariable Long id) throws ItemNotFoundException {
        byte[] logo = fieldService.getFieldImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(logo);
    }

    @PostMapping(produces = "application/json",consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE})
    @Operation(summary = "Create a new field")
    @ResponseStatus(HttpStatus.CREATED)
    FieldResponseDTO createField(
            @Valid @ModelAttribute FieldCreateDTO fieldCreate, HttpServletRequest request
    ) throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return fieldService.createField(fieldCreate, user).asResponseDTO();
    }

    @PatchMapping(value = "/{id}", produces = "application/json", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE})
    @Operation(summary = "Updates a field")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "404", description = "Field not found", content = @Content)
    FieldResponseDTO updateField(
            @PathVariable @Positive long id,
            @ModelAttribute FieldUpdateDTO fieldUpdateDTO,
                    HttpServletRequest request
    ) throws MethodArgumentNotValidException, ItemNotFoundException, InsufficientPermitionException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return fieldService.updateField(id, fieldUpdateDTO, user).asResponseDTO();
    }

    @DeleteMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Delete a field")
    @ResponseStatus(HttpStatus.OK)
    void deleteField(
            @PathVariable Long id, HttpServletRequest request
    ) throws MethodArgumentNotValidException, ItemNotFoundException, InsufficientPermitionException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        fieldService.deleteField(id, user);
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

    
}
