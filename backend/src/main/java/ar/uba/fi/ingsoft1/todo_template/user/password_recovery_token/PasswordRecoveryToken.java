package ar.uba.fi.ingsoft1.todo_template.user.password_recovery_token;

import java.util.Date;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(name = "password_recovery_token")
@Data
@NoArgsConstructor
public class PasswordRecoveryToken {
    
    @Id
    @Column
    private String token;

    @Column
    private boolean used = false;

    @Column
    private Date validUntil;

    @Column
    private String email;

    @Transient
    private final int lifetime = 1200000;

    public PasswordRecoveryToken(String email) {
        String token = UUID.randomUUID().toString();
        Date now = new Date();
        this.validUntil = new Date(now.getTime() + lifetime);
        this.token = token;
        this.email = email;
    }

    public boolean isValid() {
        Date now = new Date();
        return this.validUntil.after(now) && !this.used;
    }

    public void setUsed() {
        this.used = true;
    }
}
