package ar.uba.fi.ingsoft1.todo_template.tournament.exception;

public class NotTheTournamentOrganizerException extends Exception {
    public NotTheTournamentOrganizerException() {
        super("You are not the tournament organizer");
    }
}
