package ar.uba.fi.ingsoft1.todo_template.user;

import java.io.IOException;
import java.util.function.Function;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserCreateDTO(
        @NotBlank String name,
        @NotBlank String lastname,
        @NotBlank @Email(regexp = ".+[@].+[\\.].+") String email,
        MultipartFile profilePicture,
        @NotNull @Positive @Min(18) Integer age,
        @NotNull Gender gender,
        @NotBlank String zone,
        @NotBlank String password) implements UserCredentials {
    public User asUser(Function<String, String> encryptPassword) throws IOException {
        User user = User.builder()
                .name(this.name)
                .lastname(this.lastname)
                .email(this.email)
                .profilePicture((profilePicture != null && !profilePicture.isEmpty())
                        ? profilePicture.getBytes()
                        : null)
                .age(this.age)
                .gender(this.gender)
                .zone(this.zone)
                .password(encryptPassword.apply(this.password))
                .active(false)
                .role("USER")
                .build();
        return user;
    }

    public User asAdmin(Function<String, String> encryptPassword) throws IOException {
        User user = this.asUser(encryptPassword);
        user.setRole("ADMIN");
        return user;
    }

    public String username() {
        return this.email;
    }
}
