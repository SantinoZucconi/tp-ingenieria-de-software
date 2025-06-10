package ar.uba.fi.ingsoft1.todo_template.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import java.io.IOException;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.user.exception.password_recovery.PasswordRecoveryException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
@RestController
@RequestMapping("/users")
@Tag(name = "1 - Users")
@AllArgsConstructor
public class UserRestController {
        private final UserService userService;

        @PostMapping(produces = "application/json", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        @Operation(summary = "Create a new user", responses = {
                        @ApiResponse(responseCode = "201", description = "User created succesfully."),
                        @ApiResponse(responseCode = "409", description = "User could not be created.")
        })
        ResponseEntity<UserResponseDTO> signUp(
                        @Valid @NonNull @ModelAttribute UserCreateDTO data) throws MethodArgumentNotValidException, IOException {
                Optional<UserResponseDTO> user = userService.createUser(data);
                ResponseEntity<UserResponseDTO> res = user.isPresent()
                                ? new ResponseEntity<UserResponseDTO>(user.get(), HttpStatus.CREATED)
                                : new ResponseEntity<UserResponseDTO>(HttpStatus.CONFLICT);
                return res;
        }

        @GetMapping("/confirmation")
        @Operation(summary = "Activates an account", responses = {
                @ApiResponse(responseCode = "200", description = "Account succesfully activated."),
                @ApiResponse(responseCode = "209", description = "Account does not exists.")
        })
        public ResponseEntity<Void> confirmAccount(@RequestParam("token") String data) {
                Optional<String> confirmed = userService.confirmAccount(data);
                ResponseEntity<Void> res = confirmed.isPresent() ? ResponseEntity.ok().build()
                                : new ResponseEntity<Void>(HttpStatus.CONFLICT);
                return res;
        }

        @PostMapping("/password-recovery") 
        @Operation(summary = "Sends email to recover password", responses = {
                        @ApiResponse(responseCode = "200", description = "Email sent successfully."),
        })
        @ResponseStatus(HttpStatus.OK)
        public String recoverPassword(@RequestBody String email) {
                return userService.recoverPassword(email);
        }

        @PostMapping("/password-recovery/change")
        @Operation(summary = "Changes the password using a token", responses = {
                        @ApiResponse(responseCode = "200", description = "Password changed successfully."),
                        @ApiResponse(responseCode = "400", description = "Invalid token or passwords do not match.")
        })
        public ResponseEntity<String> changePassword(@RequestParam("token") String token, @NonNull String password,
                        @NonNull String confirmation) {
                try {
                        String response = userService.changePassword(token, password, confirmation);
                        return new ResponseEntity<String>(response, HttpStatus.OK);
                } catch (PasswordRecoveryException e) {
                        return new ResponseEntity<String>(e.getMessage(), HttpStatus.BAD_REQUEST);
                }
        }
        
        @GetMapping("/{id}/profilePicture")
        @Operation(summary = "Get the profile picture of a user", responses = {
                        @ApiResponse(responseCode = "200", description = "Profile picture retrieved successfully."),
                        @ApiResponse(responseCode = "404", description = "User not found.")
        })
        public ResponseEntity<byte[]> getProfilePicture(@PathVariable Long id) {
                byte[] profilePicture = userService.getProfilePicture(id);
                return ResponseEntity.ok()
                                .contentType(MediaType.IMAGE_JPEG)
                                .body(profilePicture);
        }
        
        @PostMapping(value = "/admin", produces = "application/json", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        @Operation(summary = "Create a new admin user", responses = {
                        @ApiResponse(responseCode = "201", description = "Admin user created successfully."),
                        @ApiResponse(responseCode = "409", description = "Admin user could not be created.")
        })
        public ResponseEntity<UserResponseDTO> createAdminUser(
                        @Valid @NonNull @ModelAttribute UserCreateDTO data) throws MethodArgumentNotValidException, IOException, ItemAlreadyExistsException {
                UserResponseDTO user = userService.createAdminUser(data);
                return new ResponseEntity<UserResponseDTO>(user, HttpStatus.CREATED);
        }
}
