package ar.uba.fi.ingsoft1.todo_template.tournament.exception;

public class TeamAlreadyRegisteredException extends Exception {
    public TeamAlreadyRegisteredException() {
        super("Team already registered");
    }
}
