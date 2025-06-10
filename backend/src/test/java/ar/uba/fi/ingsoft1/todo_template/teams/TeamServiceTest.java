package ar.uba.fi.ingsoft1.todo_template.teams;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;

@ExtendWith(MockitoExtension.class)
public class TeamServiceTest {

    @InjectMocks
    private TeamService teamService;

    @Mock
    private TeamRepository teamRepository;

    // @Test 
    // public void givenTwoTeams_whenOneTriesToUpdateToAAlreadyExistingName_ShouldnotBeUpdated() throws ItemAlreadyExistsException, ItemNotFoundException{
    //     when(teamRepository.existsById("Rolo")).thenReturn(true);
    //     when(teamRepository.existsById("Rolo1")).thenReturn(true);
    //     Team teamUpdate = new Team("Rolo1", null, 1, "black", "white", null,null);
    //     assertThrows(ItemAlreadyExistsException.class, () -> {
    //         teamService.updateTeam("Rolo", teamUpdate);
    //     });
    // }

    // @Test 
    // public void givenOneTeam_whenTriesToUpdateToANonExistingName_ShouldnotBeUpdated() throws ItemAlreadyExistsException, ItemNotFoundException{
    //     when(teamRepository.existsById("Rolo")).thenReturn(false);
    //     Team teamUpdate = new Team("RoloUpdated", null, 1, "black", "white",null, null);
    //     assertThrows(ItemNotFoundException.class, () -> {
    //         teamService.updateTeam("Rolo", teamUpdate);
    //     });
    // }

    // @Test 
    // public void givenOneTeam_whenTriesToCreateWithAAlreadyExistingName_ShouldnotBeCreated(){
    //     when(teamRepository.existsById("Rolo")).thenReturn(true);
    //     Team team = new Team("Rolo", null, 1, "black", "white",null, null);
    //     assertThrows(ItemAlreadyExistsException.class, () -> {
    //         teamService.createTeam(team);
    //     });
    // }
}

