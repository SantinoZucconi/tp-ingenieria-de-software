package ar.uba.fi.ingsoft1.todo_template.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ar.uba.fi.ingsoft1.todo_template.user.exception.login.LoginException;
import ar.uba.fi.ingsoft1.todo_template.user.refresh_token.RefreshDTO;

@RestController
@RequestMapping("/sessions")
@Tag(name = "2 - Sessions")
@AllArgsConstructor
class SessionRestController {

    private final UserService userService;

    @PostMapping(produces = "application/json")
    @Operation(summary = "Log in, creating a new session")
    public ResponseEntity<?> signIn(@Valid @NonNull @RequestBody UserLoginDTO data) {
        try {
            TokenDTO token = userService.loginUser(data);
            return new ResponseEntity<TokenDTO>(token, HttpStatus.OK);
        } catch (LoginException e) {
            return new ResponseEntity<String>(e.getMessage(),HttpStatus.CONFLICT);
        }
    }

    @PutMapping(produces = "application/json")
    @Operation(summary = "Refresh a session")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "401", description = "Invalid refresh token supplied", content = @Content)
    public TokenDTO refresh(
            @Valid @NonNull @RequestBody RefreshDTO data
    ) throws MethodArgumentNotValidException {
        return userService
                .refresh(data)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
