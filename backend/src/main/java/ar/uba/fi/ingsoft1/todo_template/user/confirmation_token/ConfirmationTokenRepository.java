package ar.uba.fi.ingsoft1.todo_template.user.confirmation_token;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfirmationTokenRepository extends JpaRepository<ConfirmationToken, String>{
    
}
