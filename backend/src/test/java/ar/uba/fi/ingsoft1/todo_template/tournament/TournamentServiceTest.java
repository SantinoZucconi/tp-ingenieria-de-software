package ar.uba.fi.ingsoft1.todo_template.tournament;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.teams.Team;
import ar.uba.fi.ingsoft1.todo_template.teams.TeamService;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.NotTheTournamentOrganizerException;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.TeamAlreadyRegisteredException;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.TournamentAlreadyStartedException;
import ar.uba.fi.ingsoft1.todo_template.user.User;

@ExtendWith(MockitoExtension.class)
public class TournamentServiceTest {

    @InjectMocks
    private TournamentService tournamentService;

    @Mock
    private TeamService teamService;

    @Mock
    private TournamentRepository tournamentRepository;

    @Test 
    public void givenOneTeamAndOneTournament_whenTriesToRegisterWhenAlreadyRegistered_ShouldRaiseException() throws ItemNotFoundException, TeamAlreadyRegisteredException{
        Team team = Team.builder().name("Rolos Team").build();
        when(tournamentRepository.findById("Rolos Tournament")).thenReturn(Optional.of(Tournament.builder().name("Rolos Tournament").teams(List.of(team)).build()));
        when(teamService.getTeam("Rolos Team")).thenReturn(team);
        assertThrows(TeamAlreadyRegisteredException.class, () -> {
            tournamentService.registerTeamToATournament("Rolos Team", "Rolos Tournament");
        });
    }

    @Test 
    public void givenOneTournament_whenTriesToEditWhileOngoing_ShouldRaiseException(){
        User organizer = User.builder().email("rolo@gmail.com").build();
        when(tournamentRepository.findById("Rolos Tournament")).thenReturn(Optional.of(Tournament.builder().name("Rolos Tournament").organizer(organizer).status(TournamentStatus.CLOSED).startDate(Date.valueOf(LocalDate.now().minusDays(1))).build()));
        assertThrows(TournamentAlreadyStartedException.class, () -> {
            tournamentService.updateTournament("Rolos Tournament", Tournament.builder().name("Rolos Tournament").startDate(Date.valueOf(LocalDate.now())).organizer(organizer).build().toDTO(), organizer);
        });
    }

    @Test 
    public void givenOneTournament_whenTriesToUpdateItsNameToAAlreadyTakenName_ShouldRaiseException(){
        User organizer = User.builder().email("rolo@gmail.com").build();
        when(tournamentRepository.findById("Rolos Tournament")).thenReturn(Optional.of(Tournament.builder().name("Rolos Tournament").organizer(organizer).status(TournamentStatus.CLOSED).startDate(Date.valueOf(LocalDate.now().minusDays(1))).build()));
        when(tournamentRepository.existsById("Rolos Tournament2")).thenReturn(true);
        assertThrows(ItemAlreadyExistsException.class, () -> {
            tournamentService.updateTournament("Rolos Tournament", Tournament.builder().name("Rolos Tournament2").startDate(Date.valueOf(LocalDate.now())).organizer(organizer).build().toDTO(), organizer);
        });
    }

    @Test 
    public void givenOneTournament_whenAnotherUserTriesToEdit_ShouldRaiseException(){
        User organizer = User.builder().email("rolo@gmail.com").build();
        User another_user = User.builder().email("evilrolo@gmail.com").build();
        when(tournamentRepository.findById("Rolos Tournament")).thenReturn(Optional.of(Tournament.builder().name("Rolos Tournament").organizer(organizer).status(TournamentStatus.CLOSED).startDate(Date.valueOf(LocalDate.now().minusDays(1))).build()));
        assertThrows(NotTheTournamentOrganizerException.class, () -> {
            tournamentService.updateTournament("Rolos Tournament", Tournament.builder().name("Rolos Tournament").startDate(Date.valueOf(LocalDate.now())).organizer(organizer).build().toDTO(), another_user);
        });
    }

    @Test 
    public void givenOneTournament_whenTriesToDeleteWhenOngoing_ShouldRaiseException(){
        User organizer = User.builder().email("rolo@gmail.com").build();
        when(tournamentRepository.findById("Rolos Tournament")).thenReturn(Optional.of(Tournament.builder().name("Rolos Tournament").organizer(organizer).status(TournamentStatus.CLOSED).startDate(Date.valueOf(LocalDate.now().minusDays(1))).build()));
        assertThrows(TournamentAlreadyStartedException.class, () -> {
            tournamentService.deleteTournament("Rolos Tournament", organizer);
        });
    }

    @Test 
    public void givenOneTournament_whenAnotherUserTriesToDelete_ShouldRaiseException(){
        User organizer = User.builder().email("rolo@gmail.com").build();
        User another_user = User.builder().email("evilrolo@gmail.com").build();
        when(tournamentRepository.findById("Rolos Tournament")).thenReturn(Optional.of(Tournament.builder().name("Rolos Tournament").organizer(organizer).status(TournamentStatus.CLOSED).startDate(Date.valueOf(LocalDate.now().minusDays(1))).build()));
        assertThrows(NotTheTournamentOrganizerException.class, () -> {
            tournamentService.deleteTournament("Rolos Tournament", another_user);
        });
    }
}

