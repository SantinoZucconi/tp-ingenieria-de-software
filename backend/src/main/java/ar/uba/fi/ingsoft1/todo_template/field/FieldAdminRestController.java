package ar.uba.fi.ingsoft1.todo_template.field;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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

@RestController
@RequestMapping("/admin/field")
@Tag(name = "Admin Fields")
@AllArgsConstructor
public class FieldAdminRestController {
    
    private final FieldService fieldService;
    private final UserService userService;
    private final UtilService utilService;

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

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all fields owned by the administrator")
    @ResponseStatus(HttpStatus.OK)
    Page<FieldResponseDTO> getAllFieldsOwnedByAdmin(
            @ParameterObject Pageable pageable, HttpServletRequest request
    ) throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return fieldService.getFieldsOwnedByAdmin(pageable, user).map(Field::asResponseDTO);
    }
}
