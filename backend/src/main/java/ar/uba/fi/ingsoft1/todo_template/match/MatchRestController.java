package ar.uba.fi.ingsoft1.todo_template.match;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ar.uba.fi.ingsoft1.todo_template.common.UtilService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.InsufficientPermitionException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.MatchException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import ar.uba.fi.ingsoft1.todo_template.user.UserService;

@RestController
@RequestMapping("/matches")
@Tag(name = "3 - Matches")
@AllArgsConstructor
public class MatchRestController {

    private final MatchService matchService;
    private final UtilService utilService;
    private final UserService userService;

    @PostMapping(value = "/closed", produces = "application/json")
    @Operation(summary = "Creates a closed match")
    @ResponseStatus(HttpStatus.CREATED)
    ClosedMatchResponseDTO createClosedMatch(@Valid @RequestBody ClosedMatchCreateDTO data, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return matchService.createClosedMatch(data, user).asResponseDTO();
    }

    @PostMapping(value = "/open", produces = "application/json")
    @Operation(summary = "Creates an open match")
    @ResponseStatus(HttpStatus.CREATED)
    OpenMatchResponseDTO createOpenMatch(@Valid @RequestBody OpenMatchCreateDTO data, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return matchService.createOpenMatch(data, user).asResponseDTO();
    }

    @DeleteMapping(path = "/{id}")
    @Operation(summary = "Deletes a closed match by id")
    @ResponseStatus(HttpStatus.OK)
    void deleteMatch(@PathVariable Long id, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException, InsufficientPermitionException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        matchService.deleteClosedMatch(id, user);
    }

    @DeleteMapping(path = "/open/{id}")
    @Operation(summary = "Deletes an open match by id")
    @ResponseStatus(HttpStatus.OK)
    void deleteOpenMatch(@PathVariable Long id, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException, InsufficientPermitionException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        matchService.deleteOpenMatch(id, user);
    }

    @GetMapping(path = "/open")
    @Operation(summary = "Get all open matches")
    @ResponseStatus(HttpStatus.OK)
    Page<OpenMatchResponseDTO> getOpenMatches(@Valid @ParameterObject Pageable pageable)
            throws MethodArgumentNotValidException {
        return matchService.getOpenMatches(pageable).map(OpenMatch::asResponseDTO);
    }

    @PostMapping(path = "/open/{id}")
    @Operation(summary = "Join an open match by id")
    ResponseEntity<String> joinOpenMatch(@PathVariable Long id, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        try {
            matchService.joinOpenMatch(id, user);
            return ResponseEntity.ok().build();
        } catch (MatchException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @DeleteMapping(path = "/open/{id}/leave")
    @Operation(summary = "Leave an open match by id")
    ResponseEntity<String> leaveOpenMatch(@PathVariable Long id, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        try {
            matchService.leaveOpenMatch(id, user);
            return ResponseEntity.ok().build();
        } catch (MatchException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PatchMapping(path = "/open/{id}")
    @Operation(summary = "Updates the organizer of an open match")
    @ResponseStatus(HttpStatus.OK)
    void updateOpenMatchOrganizer(@PathVariable Long id, @RequestBody Long newOrganizerId, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException, InsufficientPermitionException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        User newOrganizer = userService.getUserById(newOrganizerId);
        matchService.updateOpenMatchOrganizer(id, user, newOrganizer);
    }

    @GetMapping(path = "/closed/future/me")
    @Operation(summary = "Get all future closed matches of the authenticated user")
    @ResponseStatus(HttpStatus.OK)
    Page<ClosedMatchResponseDTO> getMyFutureClosedMatches(@Valid @ParameterObject Pageable pageable,
            HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return matchService.getMyFutureClosedMatches(pageable, user).map(ClosedMatch::asResponseDTO);
    }

    @GetMapping(path = "/closed/me")
    @Operation(summary = "Get all closed matches of the authenticated user")
    @ResponseStatus(HttpStatus.OK)
    Page<ClosedMatchResponseDTO> getMyClosedMatches(@Valid @ParameterObject Pageable pageable, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return matchService.getAllClosedMatchesByPlayer(pageable, user).map(ClosedMatch::asResponseDTO);
    }

    
    @GetMapping(path = "/open/future/me")
    @Operation(summary = "Get all future open matches of the authenticated user")
    @ResponseStatus(HttpStatus.OK)
    Page<OpenMatchResponseDTO> getMyFutureOpenMatches(@Valid @ParameterObject Pageable pageable,
            HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return matchService.getMyFutureOpenMatches(pageable, user).map(OpenMatch::asResponseDTO);
    }

    @GetMapping(path = "/open/me")
    @Operation(summary = "Get all open matches of the authenticated user")
    @ResponseStatus(HttpStatus.OK)
    Page<OpenMatchResponseDTO> getMyOpenMatches(@Valid @ParameterObject Pageable pageable, HttpServletRequest request)
            throws MethodArgumentNotValidException, ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        User user = userService.getUserByToken(token).orElseThrow(() -> new ItemNotFoundException("user"));
        return matchService.getAllOpenMatchesByPlayer(pageable, user).map(OpenMatch::asResponseDTO);
    }
}
