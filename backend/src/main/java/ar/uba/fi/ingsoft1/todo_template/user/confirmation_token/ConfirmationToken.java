package ar.uba.fi.ingsoft1.todo_template.user.confirmation_token;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(name = "confirmation_token")
@Data
@NoArgsConstructor
public class ConfirmationToken {
    @Id
    private String token;

    @Column
    private String email;

    public ConfirmationToken(String email) {
        this.token = UUID.randomUUID().toString();
        this.email = email;
    }
}
