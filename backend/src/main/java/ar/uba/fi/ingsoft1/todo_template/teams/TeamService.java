package ar.uba.fi.ingsoft1.todo_template.teams;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.uba.fi.ingsoft1.todo_template.common.UtilService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.InsufficientPermitionException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import ar.uba.fi.ingsoft1.todo_template.user.UserService;
import lombok.AllArgsConstructor;

import java.io.IOException;
import java.util.Optional;

@Service
@AllArgsConstructor
@Transactional
public class TeamService {

    private final TeamRepository teamRepository;
    private final UtilService utilService;
    private final UserService userService;
    private final TeamMapper teamMapper;

    Page<Team> getTeams(Pageable pageable) {
        return teamRepository.findAll(pageable);
    }

    public Team getTeam(String name) throws ItemNotFoundException {
        Optional<Team> result = teamRepository.findById(name);
        if (result.isEmpty()) {
            throw new ItemNotFoundException("team");
        }
        return result.get();
    }
    Team createTeam(TeamCreateDTO teamCreate, String authHeader) throws ItemAlreadyExistsException, ItemNotFoundException, IOException {
        String token = utilService.getTokenFromAuthHeader(authHeader);
        Optional<User> maybeUser = userService.getUserByToken(token);
        if (maybeUser.isEmpty()) {
            throw new ItemNotFoundException("user");
        }
        User user = maybeUser.get();
        if(teamRepository.existsById(teamCreate.name())) {
            throw new ItemAlreadyExistsException("team");
        }
        return teamRepository.save(teamCreate.asTeam(user));
    }

    Team updateTeam(String name, TeamUpdateDTO teamUpdate, User user)
            throws ItemNotFoundException, ItemAlreadyExistsException, InsufficientPermitionException, IOException {
        Optional<Team> maybeTeam = teamRepository.findById(name);
        if (maybeTeam.isEmpty()) {
            throw new ItemNotFoundException("team");
        }
        Team team = maybeTeam.get();
        if (!team.getCaptain().equals(user)) {
            throw new InsufficientPermitionException("Only the team captain can update the team");
        }

        teamMapper.toTeam(teamUpdate, team);
        return teamRepository.save(team);
    }

    public byte[] getLogo(String name) throws ItemNotFoundException {
        Team team = getTeam(name);
        return team.getLogo() != null ? team.getLogo() : new byte[0];
    }

    public void deleteTeam(String name, User user) throws ItemNotFoundException, InsufficientPermitionException {
        Optional<Team> maybeTeam = teamRepository.findById(name);
        if (maybeTeam.isEmpty()) {
            throw new ItemNotFoundException("team");
        }
        Team team = maybeTeam.get();
        if (!team.getCaptain().equals(user)) {
            throw new InsufficientPermitionException("Only the team captain can delete the team");
        }
        teamRepository.deleteById(name);
    }

    public Page<Team> getMyTeams(Pageable pageable, User user) {
        return teamRepository.findTeamsByMember(user.getId(), pageable);
    }
}
