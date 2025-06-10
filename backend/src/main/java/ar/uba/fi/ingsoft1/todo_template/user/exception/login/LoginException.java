package ar.uba.fi.ingsoft1.todo_template.user.exception.login;

public abstract class LoginException extends Exception{
    public LoginException(String message) {
        super(message);
    }
}
