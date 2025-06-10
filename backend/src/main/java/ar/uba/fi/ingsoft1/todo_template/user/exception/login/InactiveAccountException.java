package ar.uba.fi.ingsoft1.todo_template.user.exception.login;


public class InactiveAccountException extends LoginException {
    public InactiveAccountException() {
        super("This account must be activated in order to use the application.");
    }
}
