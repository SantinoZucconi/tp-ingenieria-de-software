package ar.uba.fi.ingsoft1.todo_template.user;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;

import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import ar.uba.fi.ingsoft1.todo_template.common.MailService;
import ar.uba.fi.ingsoft1.todo_template.user.confirmation_token.ConfirmationTokenRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MailService mailService;

    @Mock
    private ConfirmationTokenRepository confirmationTokenRepository;
    @Test
    public void whenUserIsPresent_ShouldnotBeCreated() throws IOException {
        UserCreateDTO userdto = new UserCreateDTO("Bob", "Dylan", "email@gmail.com",null, 23, Gender.MALE,
                "Devoto", "password");
        User user = userdto.asUser(pwd -> pwd);
        when(userRepository.findByEmail(userdto.username())).thenReturn(Optional.of(user));
        assertEquals(Optional.empty(), userService.createUser(userdto));
    }

    @Test
    public void whenUserIsNotPresent_ShouldBeCreated() throws IOException {
        UserCreateDTO userdto = new UserCreateDTO("Bob", "Dylan", "email@gmail.com", null, 23, Gender.MALE,
                "Devoto", "password");
        User user = userdto.asUser(pwd -> pwd);
        when(userRepository.findByEmail(userdto.username())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(userdto.password())).thenReturn(userdto.password());
        doNothing().when(mailService).sendEmail();
        assertEquals(Optional.of(user.asResponseDTO()), userService.createUser(userdto));
    }

}
