package ar.uba.fi.ingsoft1.todo_template.user;

import ar.uba.fi.ingsoft1.todo_template.config.security.JwtService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.todo_template.user.confirmation_token.ConfirmationToken;
import ar.uba.fi.ingsoft1.todo_template.user.confirmation_token.ConfirmationTokenRepository;
import ar.uba.fi.ingsoft1.todo_template.user.exception.login.InactiveAccountException;
import ar.uba.fi.ingsoft1.todo_template.user.exception.login.InvalidCredentialsException;
import ar.uba.fi.ingsoft1.todo_template.user.exception.login.LoginException;
import ar.uba.fi.ingsoft1.todo_template.user.exception.password_recovery.InvalidTokenException;
import ar.uba.fi.ingsoft1.todo_template.user.exception.password_recovery.MismatchedPasswordsException;
import ar.uba.fi.ingsoft1.todo_template.user.exception.password_recovery.PasswordRecoveryException;
import ar.uba.fi.ingsoft1.todo_template.user.password_recovery_token.PasswordRecoveryToken;
import ar.uba.fi.ingsoft1.todo_template.user.password_recovery_token.PasswordRecoveryTokenRepository;
import ar.uba.fi.ingsoft1.todo_template.user.refresh_token.RefreshDTO;
import ar.uba.fi.ingsoft1.todo_template.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.todo_template.user.refresh_token.RefreshTokenService;
import lombok.AllArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Optional;
import ar.uba.fi.ingsoft1.todo_template.common.MailService;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemAlreadyExistsException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;

@Service
@Transactional
@AllArgsConstructor
public class UserService implements UserDetailsService {

    private final JwtService jwtService;
    private final MailService mailService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final PasswordRecoveryTokenRepository passwordRecoveryTokenRepository;
    private final ConfirmationTokenRepository confirmationTokenRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository
                .findByEmail(username)
                .orElseThrow(() -> {
                    var msg = String.format("Username '%s' not found", username);
                    return new UsernameNotFoundException(msg);
                });
    }

    public Optional<UserResponseDTO> createUser(UserCreateDTO data) throws IOException {
        if (userRepository.findByEmail(data.username()).isPresent()) {
            return Optional.empty();
        }
        User user = data.asUser(passwordEncoder::encode);
        userRepository.save(user);
        ConfirmationToken confirmationToken = new ConfirmationToken(user.getEmail());
        confirmationTokenRepository.save(confirmationToken);
        String subject = "Confirm your account";
        String body = "To confirm your account, please click here : "
                + "http://localhost:3000/validateAccount?token=" + confirmationToken.getToken();
        mailService.setMessage(user.getUsername(),subject, body);
        mailService.sendEmail();
        return Optional.of(user.asResponseDTO());
    }

    public Optional<String> confirmAccount(String data) {
        Optional<ConfirmationToken> maybeConfirmationToken = confirmationTokenRepository.findById(data);
        if (maybeConfirmationToken.isEmpty()) {
            return Optional.empty();
        }
        ConfirmationToken confirmationToken = maybeConfirmationToken.get();
        String email = confirmationToken.getEmail();
        User confirmedUser = userRepository.findByEmail(email).get();
        confirmedUser.setActive(true);
        userRepository.save(confirmedUser);
        return Optional.of("Your account is now active");
    }

    public TokenDTO loginUser(UserCredentials data) throws LoginException {
        Optional<User> maybeUser = userRepository.findByEmail(data.username());
        if (maybeUser.isEmpty() || !passwordEncoder.matches(data.password(), maybeUser.get().password())) {
            throw new InvalidCredentialsException();
        }
        User user = maybeUser.get();
        if (!user.isActive()) {
            throw new InactiveAccountException();
        }

        return generateTokens(user);
    }

    public String recoverPassword(String email) {
        Optional<User> maybeUser = userRepository.findByEmail(email);
        if (maybeUser.isPresent()) {
            PasswordRecoveryToken tokenObject = new PasswordRecoveryToken(email);
            passwordRecoveryTokenRepository.save(tokenObject);
            String token = tokenObject.getToken();
            String subject = "Recover your password";
            String body = "To recover your password please click in the following link "
            + "http://localhost:3000/recoverPassword?token=" + token;
            mailService.setMessage(email, subject, body);
            mailService.sendEmail();
        }
        return "If the email address is registered, you will receive a link to reset your password.";
    }

    public String changePassword(String token, String password, String confirmation) throws PasswordRecoveryException {
        Optional<PasswordRecoveryToken> maybeTokenObject = passwordRecoveryTokenRepository.findById(token);
        if (maybeTokenObject.isEmpty() || !maybeTokenObject.get().isValid()) {
            throw new InvalidTokenException();
        }
        PasswordRecoveryToken tokenObject = maybeTokenObject.get();
        if (!password.equals(confirmation)) {
            throw new MismatchedPasswordsException();
        }
        String email = tokenObject.getEmail();
        User user = userRepository.findByEmail(email).get();
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        tokenObject.setUsed();
        passwordRecoveryTokenRepository.save(tokenObject);
        return "Password succesfully changed";
    }

    public Optional<TokenDTO> refresh(RefreshDTO data) {
        return refreshTokenService.findByValue(data.refreshToken())
                .map(RefreshToken::user)
                .map(this::generateTokens);
    }

    public Optional<User> getUserByToken(String token) {
        Optional<JwtUserDetails> maybeUserDetails = jwtService.extractVerifiedUserDetails(token);
        if (maybeUserDetails.isEmpty()) {
            return Optional.empty();
        }
        String username = maybeUserDetails.get().username();
        Optional<User> maybeUser = userRepository.findByEmail(username);
        if (maybeUser.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(maybeUser.get());
    }

    public byte[] getProfilePicture(Long id) {
        Optional<User> maybeUser = userRepository.findById(id);
        if (maybeUser.isEmpty()) {
            return new byte[0];
        }
        User user = maybeUser.get();
        if (user.getProfilePicture() == null || user.getProfilePicture().length == 0) {
            return new byte[0];
        }
        return user.getProfilePicture();
    }

    public User getUserById(Long id) throws ItemNotFoundException {
        return userRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("User with id " + id + " not found"));
    }

    public UserResponseDTO createAdminUser(UserCreateDTO data) throws IOException, ItemAlreadyExistsException {
        if (userRepository.findByEmail(data.username()).isPresent()) {
            throw new ItemAlreadyExistsException("User already exists");
        }
        User user = data.asAdmin(passwordEncoder::encode);
        userRepository.save(user);
        ConfirmationToken confirmationToken = new ConfirmationToken(user.getEmail());
        confirmationTokenRepository.save(confirmationToken);
        String subject = "Confirm your account";
        String body = "To confirm your account, please click here : "
                + "http://localhost:3000/validateAccount?token=" + confirmationToken.getToken();
        mailService.setMessage(user.getUsername(),subject, body);
        mailService.sendEmail();
        return user.asResponseDTO();
    } 

    private TokenDTO generateTokens(User user) {
        String accessToken = jwtService.createToken(new JwtUserDetails(
                user.getUsername(),
                user.getRole()));
        RefreshToken refreshToken = refreshTokenService.createFor(user);
        return new TokenDTO(user.getRole(), accessToken, refreshToken.value());
    }

}
