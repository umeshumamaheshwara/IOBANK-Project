package iocode.web.app.service.serviceimpl;

import iocode.web.app.config.JwtService;
import iocode.web.app.dto.requestdto.UserRequestDto;
import iocode.web.app.dto.requestdto.LoginRequestDto;
import iocode.web.app.dto.responsedto.AuthResponseDto;
import iocode.web.app.dto.responsedto.UserResponseDto;
import iocode.web.app.entity.User;
import iocode.web.app.exception.EmailAlreadyExistsException;
import iocode.web.app.exception.UsernameAlreadyExistsException;
import iocode.web.app.repository.UserRepository;
import iocode.web.app.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserResponseDto register(UserRequestDto request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        if (userRepository.existsByUsernameIgnoreCase

                (request.username())) {
            throw new UsernameAlreadyExistsException("Username already exists");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .dob(request.dob())
                .tel(request.tel())
                .tag(request.tag())
                .password(passwordEncoder.encode(request.password()))
                .gender(request.gender())
                .roles(request.roles())
                .build();

        User saved = userRepository.save(user);

        return new UserResponseDto(
                saved.getUid(),
                saved.getUsername(),
                saved.getEmail(),
                saved.getFirstName(),
                saved.getLastName(),
                saved.getTel(),
                saved.getGender(),
                saved.getRoles(),
                saved.getCreatedAt()
        );
    }


    @Override
    public AuthResponseDto authenticateUser(LoginRequestDto request) {
        log.info("Authenticating user: {}", request.username());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()));

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = jwtService.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getUsername())
                        .password(user.getPassword())
                        .authorities(user.getRoles().toArray(new String[0]))
                        .build()
        );

        return new AuthResponseDto(
                token,
                user.getUsername(),
                user.getEmail(),
                user.getRoles()
        );
    }

}