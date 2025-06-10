package ar.uba.fi.ingsoft1.todo_template.match.exception;

public class NotJoinedException extends MatchException {
    public NotJoinedException() {
        super("The user is not part of this match.");
    }
    
}
