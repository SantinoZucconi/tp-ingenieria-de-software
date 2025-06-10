package ar.uba.fi.ingsoft1.todo_template.user.exception.password_recovery;

public class InvalidTokenException extends PasswordRecoveryException {
    public InvalidTokenException() {
        super("The token is no longer valid, please generate another one");
    }
}
