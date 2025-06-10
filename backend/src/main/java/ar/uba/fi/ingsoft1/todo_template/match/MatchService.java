package ar.uba.fi.ingsoft1.todo_template.match;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ar.uba.fi.ingsoft1.todo_template.common.MailService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.InsufficientPermitionException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.field.Field;
import ar.uba.fi.ingsoft1.todo_template.field.FieldService;
import ar.uba.fi.ingsoft1.todo_template.field.Reservation;
import ar.uba.fi.ingsoft1.todo_template.match.exception.AlreadyJoinedException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.AlreadyStartedException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.ConfirmedMatchException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.FullMatchException;
import ar.uba.fi.ingsoft1.todo_template.match.exception.NotJoinedException;
import ar.uba.fi.ingsoft1.todo_template.teams.Team;
import ar.uba.fi.ingsoft1.todo_template.teams.TeamService;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import lombok.AllArgsConstructor;


@Service
@Transactional
@AllArgsConstructor
class MatchService {

    private final ClosedMatchRepository closedMatchRepository;
    private final OpenMatchRepository openMatchRepository;
    private final FieldService fieldService;
    private final TeamService teamService;
    private final MailService mailService;
    
    public ClosedMatch createClosedMatch(ClosedMatchCreateDTO data, User user)
            throws ItemNotFoundException {
        if (data.team_1() == data.team2()) {
            throw new IllegalArgumentException("The teams must be different");
        }
        Field field = fieldService.getField(data.field());
        Reservation reservation = new Reservation(data.date(), data.startHour(), data.endHour());
        field.checkAvailability(reservation);
        Team team1 = teamService.getTeam(data.team_1());
        Team team2 = teamService.getTeam(data.team2());

        ClosedMatch closedMatch = closedMatchRepository
                .save(data.asClosedMatch(user, field, team1, team2));
        String subject = "Closed match created";
        String body = String.format("Details:\n" +
                "Field: %s\n" +
                "Zone: %s\n" +
                "Address: %s\n" +
                "Team 1: %s\n" +
                "Team 2: %s\n" +
                "Date: %s\n" +
                "Start hour: %s\n" +
                "End hour: %s\n",
                field.getName(), field.getZone(),field.getAddress(), team1.getName(), team2.getName(),
                closedMatch.getDate(), closedMatch.getStartHour(), closedMatch.getEndHour());
        mailService.setMessage(user.getEmail(), subject, body);
        mailService.sendEmail();
        return closedMatch;
    }

    public OpenMatch createOpenMatch(OpenMatchCreateDTO data, User user) throws ItemNotFoundException {
        Field field = fieldService.getField(data.field());
        Reservation reservation = new Reservation(data.date(), data.startHour(), data.endHour());
        field.checkAvailability(reservation);
        OpenMatch openMatch = openMatchRepository.save(data.asOpenMatch(user, field));
        String subject = "Open match created";
        String body = String.format("Details:\n" +
                "Field: %s\n" +
                "Zone: %s\n" +
                "Address: %s\n" +
                "Date: %s\n" +
                "Start hour: %s\n" + 
                "End hour: %s\n",
                field.getName(), field.getZone(),field.getAddress(),
                openMatch.getDate(), openMatch.getStartHour(), openMatch.getEndHour());
        mailService.setMessage(user.getEmail(), subject, body);
        mailService.sendEmail();
        return openMatch;
    }

    public void deleteClosedMatch(Long id, User user) throws ItemNotFoundException, InsufficientPermitionException {
        Optional<ClosedMatch> maybeMatch = closedMatchRepository.findById(id);
        if (maybeMatch.isEmpty()) {
            throw new ItemNotFoundException("Closed match");
        }
        ClosedMatch match = maybeMatch.get();
        if (!match.getOrganizer().equals(user)) {
            throw new InsufficientPermitionException("Only the organizer can delete the match");
        }
        closedMatchRepository.deleteById(id);
    }

    public void deleteOpenMatch(Long id, User user) throws ItemNotFoundException, InsufficientPermitionException {
        Optional<OpenMatch> maybeMatch = openMatchRepository.findById(id);
        if (maybeMatch.isEmpty()) {
            throw new ItemNotFoundException("Open match");
        }
        OpenMatch match = maybeMatch.get();
        if (!match.getOrganizer().equals(user)) {
            throw new InsufficientPermitionException("Only the organizer can delete the match");
        }

        openMatchRepository.deleteById(id);
    }

    public Page<OpenMatch> getOpenMatches(Pageable pageable) {
        return openMatchRepository.findAllAvailableMatches(LocalDate.now(), LocalTime.now(),pageable);
    }

    public void joinOpenMatch(Long id, User user)
            throws ItemNotFoundException, AlreadyJoinedException, FullMatchException, AlreadyStartedException {
        Optional<OpenMatch> maybeMatch = openMatchRepository.findById(id);
        if (maybeMatch.isEmpty()) {
            throw new ItemNotFoundException("Open match");
        }
        OpenMatch match = maybeMatch.get();
        match.addPlayer(user);
    }
    
    public void leaveOpenMatch(Long id, User user) throws ItemNotFoundException, NotJoinedException, AlreadyStartedException, ConfirmedMatchException {
        Optional<OpenMatch> maybeMatch = openMatchRepository.findById(id);
        if (maybeMatch.isEmpty()) {
            throw new ItemNotFoundException("Open match");
        }
        OpenMatch match = maybeMatch.get();
        match.leave(user);
        openMatchRepository.save(match);
    }

    public void updateOpenMatchOrganizer(Long matchId, User organizer, User newOrganizer) throws ItemNotFoundException, InsufficientPermitionException {
        Optional<OpenMatch> maybeMatch = openMatchRepository.findById(matchId);
        if (maybeMatch.isEmpty()) {
            throw new ItemNotFoundException("Open match");
        }
        OpenMatch match = maybeMatch.get();
        if (!match.getOrganizer().equals(organizer)) {
            throw new InsufficientPermitionException("Only the current organizer can update the organizer");
        }

        if (!match.getPlayers().contains(newOrganizer)) {
            throw new IllegalArgumentException("New organizer must be a player in the match");
        }
        if (newOrganizer.equals(match.getOrganizer())) {
            throw new IllegalArgumentException("New organizer must be different from the current organizer");
        }
        match.setOrganizer(newOrganizer);
        openMatchRepository.save(match);
    }

    public Page<ClosedMatch> getAllClosedMatchesByPlayer(Pageable pageable, User user) {
        return closedMatchRepository.findAllMatchesByPlayer(user, pageable);
    }
    
    public Page<OpenMatch> getMyFutureOpenMatches(Pageable pageable, User user) {
        return openMatchRepository.findFutureMatchesByPlayer(user, pageable, LocalDate.now(), LocalTime.now());
    }

    public Page<OpenMatch> getAllOpenMatchesByPlayer(Pageable pageable, User player) {
        return openMatchRepository.findAllMatchesByPlayer(player, pageable);
    }

    public Page<ClosedMatch> getMyFutureClosedMatches(Pageable pageable, User user) {
        return closedMatchRepository.findFutureMatchesByPlayer(user, pageable, LocalDate.now(), LocalTime.now());
    }
}

