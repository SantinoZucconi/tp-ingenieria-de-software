package ar.uba.fi.ingsoft1.todo_template.teams;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import java.io.IOException;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ar.uba.fi.ingsoft1.todo_template.common.UtilService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.InsufficientPermitionException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import ar.uba.fi.ingsoft1.todo_template.user.UserService;

@RestController
@RequestMapping("/teams")
@Tag(name = "Teams")
@AllArgsConstructor
public class TeamRestController {

    private final TeamService teamService;
    private final UtilService utilService;
    private final UserService userService;

    @GetMapping(produces = "application/json")
    @Operation(summary = "Gets a list of teams")
    @ResponseStatus(HttpStatus.OK)
    Page<TeamResponseDTO> getTeams(@ParameterObject Pageable pageable) throws MethodArgumentNotValidException {
        return teamService.getTeams(pageable).map(Team::asResponseDTO);
    }

    @GetMapping(path = "/{id}", produces = "application/json")
    @Operation(summary = "Gets a team by id")
    @ResponseStatus(HttpStatus.OK)
    TeamResponseDTO getTeamById(@PathVariable String id) throws MethodArgumentNotValidException, ItemNotFoundException {
        return teamService.getTeam(id).asResponseDTO();
    }

    @PostMapping(produces = "application/json",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Creates a team")
    @ResponseStatus(HttpStatus.CREATED)
    TeamResponseDTO createTeam(@Valid @ModelAttribute TeamCreateDTO data, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemAlreadyExistsException, ItemNotFoundException, IOException {
        String authHeader = request.getHeader("Authorization");
        return teamService.createTeam(data, authHeader).asResponseDTO();
    }

    @PatchMapping(path = "/{id}", produces = "application/json", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Updates a team")
    @ResponseStatus(HttpStatus.OK)
    TeamResponseDTO updateTeam(@ModelAttribute TeamUpdateDTO teamUpdate, @PathVariable String id, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException, ItemAlreadyExistsException, InsufficientPermitionException, IOException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return teamService.updateTeam(id,teamUpdate, user).asResponseDTO();
    }

    
    @GetMapping("/{id}/logo")
    public ResponseEntity<byte[]> getProfilePicture(@PathVariable String id) throws ItemNotFoundException {
        byte[] logo = teamService.getLogo(id);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(logo);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletes a team")

    @ResponseStatus(HttpStatus.OK)
    public void deleteTeam(@PathVariable String id, HttpServletRequest request)
            throws ItemNotFoundException, InsufficientPermitionException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        teamService.deleteTeam(id, user);
    }
    
    @GetMapping("/me")
    @Operation(summary = "Gets the teams of the authenticated user")
    @ResponseStatus(HttpStatus.OK)
    public Page<TeamResponseDTO> getMyTeams(@ParameterObject Pageable pageable, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return teamService.getMyTeams(pageable, user).map(Team::asResponseDTO);
    }
}
