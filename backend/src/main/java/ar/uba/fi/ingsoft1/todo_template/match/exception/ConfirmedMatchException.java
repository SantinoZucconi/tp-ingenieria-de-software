package ar.uba.fi.ingsoft1.todo_template.match.exception;

public class ConfirmedMatchException extends MatchException {
    public ConfirmedMatchException() {
        super("The match has already been confirmed and cannot be modified.");
    }
}
