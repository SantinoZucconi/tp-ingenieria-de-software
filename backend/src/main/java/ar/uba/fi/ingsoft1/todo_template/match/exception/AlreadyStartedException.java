package ar.uba.fi.ingsoft1.todo_template.match.exception;

public class AlreadyStartedException extends MatchException {
    public AlreadyStartedException() {
        super("The match has already started and cannot accept more players.");
    }
    
}
