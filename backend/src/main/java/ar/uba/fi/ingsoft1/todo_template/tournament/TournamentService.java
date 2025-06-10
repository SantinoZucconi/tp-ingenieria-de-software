package ar.uba.fi.ingsoft1.todo_template.tournament;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.uba.fi.ingsoft1.todo_template.common.MailService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.InvalidArgumentsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.teams.Team;
import ar.uba.fi.ingsoft1.todo_template.teams.TeamService;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.NotTheTournamentOrganizerException;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.TeamAlreadyRegisteredException;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.TournamentAlreadyStartedException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
@AllArgsConstructor
class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final TeamService teamService;
    private final MailService mailService;

    Page<Tournament> getTournaments(Pageable pageable) {
        return tournamentRepository.findAll(pageable);
    }

    Tournament getTournament(String name) throws ItemNotFoundException{
        Optional<Tournament> result = tournamentRepository.findById(name);
        if(result.isEmpty()){
            throw new ItemNotFoundException("tournament");
        }
        return result.get();
    }

    Tournament createTournament(TournamentCreateDTO tournamentCreate, User user)
            throws ItemAlreadyExistsException, ItemNotFoundException, InvalidArgumentsException {
        if (tournamentCreate.startDate().after(tournamentCreate.endDate())) {
            throw new InvalidArgumentsException("The start date must be before the end date");
        }
        if (tournamentRepository.existsById(tournamentCreate.name())) {
            throw new ItemAlreadyExistsException("tournament");
        }
        return tournamentRepository.save(tournamentCreate.asTournament(user));
   }

   Tournament registerTeamToATournament(String teamId, String tournamentId) throws ItemNotFoundException, TeamAlreadyRegisteredException{
       Team team = teamService.getTeam(teamId);
       Tournament tournament = getTournament(tournamentId);
       tournament.addTeam(team);
       return tournamentRepository.save(tournament);
   }

    Tournament updateTournament(String name, TournamentDTO tournamentUpdate, User organizer) 
            throws ItemNotFoundException, ItemAlreadyExistsException, TournamentAlreadyStartedException, NotTheTournamentOrganizerException {
        Optional<Tournament> maybeTournament = tournamentRepository.findById(name);
        if (maybeTournament.isEmpty()){
            throw new ItemNotFoundException("tournament");
        }
        if (!tournamentUpdate.getName().equals(name) && tournamentRepository.existsById(tournamentUpdate.getName())){
            throw new ItemAlreadyExistsException("tournament");
        }
        Tournament tournament = maybeTournament.get();
        if (!tournament.getOrganizer().equals(organizer)) {
            throw new NotTheTournamentOrganizerException();
        }
        if (!LocalDate.now().isBefore(tournamentUpdate.getStartDate().toLocalDate())){
            throw new TournamentAlreadyStartedException();
        }
        tournament.setName(tournamentUpdate.getName());
        tournament.setStartDate(tournamentUpdate.getStartDate());
        tournament.setFormat(tournamentUpdate.getFormat());
        tournament.setMaxTeams(tournamentUpdate.getMaxTeams());
        tournament.setDescription(tournamentUpdate.getDescription());
        tournament.setRewards(tournamentUpdate.getRewards());
        tournament.setRegistrationFee(tournamentUpdate.getRegistrationFee());
        tournament.setStatus(tournamentUpdate.getStatus());
        return tournamentRepository.save(tournament);
    }

    void deleteTournament(String name, User organizer) throws ItemNotFoundException, TournamentAlreadyStartedException, NotTheTournamentOrganizerException {
        Optional<Tournament> maybeTournament = tournamentRepository.findById(name);
        if(maybeTournament.isEmpty()){
            throw new ItemNotFoundException("tournament");
        }
        Tournament tournament = maybeTournament.get();
        if (!tournament.getOrganizer().equals(organizer)) {
            throw new NotTheTournamentOrganizerException();
        }
        if (!LocalDate.now().isBefore(tournament.getStartDate().toLocalDate())){
            throw new TournamentAlreadyStartedException();
        }
        String subject = "Tournament Cancelled";
        String body = "We are sorry to inform you that " + tournament.getName() + " has been cancelled.";
        List<Team> teams = tournament.getTeams();
        for (Team team : teams) {
            Set<User> users = team.getMembers();
            for (User user : users) {
                mailService.setMessage(user.getEmail(), subject, body);
                mailService.sendEmail();
            }
        }
        tournamentRepository.deleteById(name);
    }

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void updateTournamentStatus(){
        List<Tournament> tournaments = tournamentRepository.findByStatus(TournamentStatus.OPEN_FOR_REGISTRATION);
        for (Tournament tournament : tournaments) {
            if (tournament.getStartDate().toLocalDate().isBefore(LocalDate.now())){
                tournament.setStatus(TournamentStatus.CLOSED);
                tournamentRepository.save(tournament);
            }
        }
    }
}
