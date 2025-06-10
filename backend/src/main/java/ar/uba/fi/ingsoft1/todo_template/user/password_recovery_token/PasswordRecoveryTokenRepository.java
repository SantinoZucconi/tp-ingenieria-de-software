package ar.uba.fi.ingsoft1.todo_template.user.password_recovery_token;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordRecoveryTokenRepository extends JpaRepository<PasswordRecoveryToken, String>{
    
}
