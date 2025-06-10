package ar.uba.fi.ingsoft1.todo_template.match.exception;

public class FullMatchException extends MatchException {
    public FullMatchException() {
        super("The match is full and cannot accept more players.");
    }
}
