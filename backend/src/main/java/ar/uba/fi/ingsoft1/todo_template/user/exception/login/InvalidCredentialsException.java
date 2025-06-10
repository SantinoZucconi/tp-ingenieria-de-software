package ar.uba.fi.ingsoft1.todo_template.user.exception.login;

public class InvalidCredentialsException extends LoginException {
    public InvalidCredentialsException() {
        super("The submitted credentials are invalid");
    }
}
