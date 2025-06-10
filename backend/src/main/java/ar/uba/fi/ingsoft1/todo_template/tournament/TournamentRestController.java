package ar.uba.fi.ingsoft1.todo_template.tournament;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.Optional;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ar.uba.fi.ingsoft1.todo_template.common.UtilService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.InvalidArgumentsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.NotTheTournamentOrganizerException;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.TeamAlreadyRegisteredException;
import ar.uba.fi.ingsoft1.todo_template.tournament.exception.TournamentAlreadyStartedException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import ar.uba.fi.ingsoft1.todo_template.user.UserService;

@RestController
@RequestMapping("/tournaments")
@Tag(name = "Tournaments")
public class TournamentRestController {

    private final TournamentService tournamentService;
    private final UtilService utilService;
    private final UserService userService;

    @Autowired
    TournamentRestController(TournamentService tournamentService, UtilService utilService, UserService userService) {
        this.tournamentService = tournamentService;
        this.utilService = utilService;
        this.userService = userService;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get a list of tournaments")
    @ResponseStatus(HttpStatus.OK)
    Page<TournamentDTO> getTournaments(@Valid @ParameterObject Pageable pageable) throws MethodArgumentNotValidException {
        return tournamentService.getTournaments(pageable).map(x -> x.toDTO());
    }

    @GetMapping(path = "/{id}", produces = "application/json")
    @Operation(summary = "Get a tournament by id")
    @ResponseStatus(HttpStatus.OK)
    TournamentDTO getTournamentById(@Valid @PathVariable String id) throws MethodArgumentNotValidException, ItemNotFoundException {
        return tournamentService.getTournament(id).toDTO();
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a tournament")
    @ResponseStatus(HttpStatus.CREATED)
    TournamentDTO createTournament(@Valid @RequestBody TournamentCreateDTO tournament, HttpServletRequest request)
            throws ItemAlreadyExistsException, ItemNotFoundException, InvalidArgumentsException {
        User user = getUser(request);
        return tournamentService.createTournament(tournament, user).toDTO();
    }

    @PostMapping(path = "/{tournamentId}/{teamId}", produces = "application/json")
    @Operation(summary = "Register a team to a tournament")
    @ResponseStatus(HttpStatus.CREATED)
    TournamentDTO registerTeam(@PathVariable String teamId, @PathVariable String tournamentId, HttpServletRequest request)
            throws ItemAlreadyExistsException, ItemNotFoundException, InvalidArgumentsException, TeamAlreadyRegisteredException {
        // User user = getUser(request);
        return tournamentService.registerTeamToATournament(teamId, tournamentId).toDTO();
    }

    @PatchMapping(path = "/{id}", produces = "application/json")
    @Operation(summary = "Update a tournament")
    @ResponseStatus(HttpStatus.OK)
    TournamentDTO updateTournament(@Valid @RequestBody TournamentDTO tournament, String id, HttpServletRequest request)
       throws ItemNotFoundException, ItemAlreadyExistsException, TournamentAlreadyStartedException, NotTheTournamentOrganizerException {
        User user = getUser(request);
        return tournamentService.updateTournament(id, tournament, user).toDTO();
    }

    @DeleteMapping(path = "/{id}", produces = "application/json")
    @Operation(summary = "Delete a tournament")
    @ResponseStatus(HttpStatus.OK)
    void deleteTournament(String id, HttpServletRequest request)
       throws ItemNotFoundException, ItemAlreadyExistsException, TournamentAlreadyStartedException, NotTheTournamentOrganizerException {
        User user = getUser(request);
        tournamentService.deleteTournament(id, user);
    }

    User getUser(HttpServletRequest request) throws ItemNotFoundException {
        String authHeader = request.getHeader("Authorization");
        String token = utilService.getTokenFromAuthHeader(authHeader);
        Optional<User> maybeUser = userService.getUserByToken(token);
        if (maybeUser.isEmpty()) {
            throw new ItemNotFoundException("user");
        }
        return maybeUser.get();
    }
}
