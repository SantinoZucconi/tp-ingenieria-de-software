package ar.uba.fi.ingsoft1.todo_template.tournament.exception;

public class TournamentAlreadyStartedException extends Exception {
    public TournamentAlreadyStartedException() {
        super("The tournament already started");
    }
}
