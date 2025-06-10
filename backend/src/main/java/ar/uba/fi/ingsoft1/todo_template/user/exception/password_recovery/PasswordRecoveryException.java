package ar.uba.fi.ingsoft1.todo_template.user.exception.password_recovery;

public abstract class PasswordRecoveryException extends Exception{
    public PasswordRecoveryException(String message) {
        super(message);
    }
}
