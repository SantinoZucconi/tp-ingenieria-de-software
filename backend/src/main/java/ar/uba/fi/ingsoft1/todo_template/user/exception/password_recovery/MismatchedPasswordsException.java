package ar.uba.fi.ingsoft1.todo_template.user.exception.password_recovery;

public class MismatchedPasswordsException extends PasswordRecoveryException {
    public MismatchedPasswordsException() {
        super("The submitted password and the confirmation are not the same");
    }
}
