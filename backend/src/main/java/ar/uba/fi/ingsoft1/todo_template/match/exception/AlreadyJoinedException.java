package ar.uba.fi.ingsoft1.todo_template.match.exception;

public class AlreadyJoinedException extends MatchException {
    public AlreadyJoinedException() {
        super("The user has already joined this match.");
    }
}
