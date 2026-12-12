package com.pedrohenrique.pagcontrolback.controllers;

import com.pedrohenrique.pagcontrolback.config.security.UserPrincipal;
import com.pedrohenrique.pagcontrolback.dtos.command.CreateUserCommand;
import com.pedrohenrique.pagcontrolback.dtos.command.UpdateUserCommand;
import com.pedrohenrique.pagcontrolback.dtos.request.*;
import com.pedrohenrique.pagcontrolback.dtos.response.LoginResponseDto;
import com.pedrohenrique.pagcontrolback.dtos.response.UserResponseDto;
import com.pedrohenrique.pagcontrolback.exceptions.ExpiredTokenException;
import com.pedrohenrique.pagcontrolback.mappers.UserMapper;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.usecases.*;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/users")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final VerifyEmailUseCase verifyEmailUseCase;
    private final ResendEmailConfirmationUseCase resendEmailConfirmationUseCase;
    private final GetAuthenticatedUserUseCase getAuthenticatedUserUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final ChangeUserPasswordUseCase changeUserPasswordUseCase;
    private final ForgotPasswordUseCase forgotPasswordUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;
    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    public UserController(
            CreateUserUseCase createUserUseCase,
            AuthenticateUserUseCase authenticateUserUseCase,
            VerifyEmailUseCase verifyEmailUseCase,
            ResendEmailConfirmationUseCase resendEmailConfirmationUseCase,
            GetAuthenticatedUserUseCase getAuthenticatedUserUseCase,
            UpdateUserProfileUseCase updateUserProfileUseCase,
            ChangeUserPasswordUseCase changeUserPasswordUseCase,
            ForgotPasswordUseCase forgotPasswordUseCase,
            ResetPasswordUseCase resetPasswordUseCase
    ) {
        this.createUserUseCase = createUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
        this.verifyEmailUseCase = verifyEmailUseCase;
        this.resendEmailConfirmationUseCase = resendEmailConfirmationUseCase;
        this.getAuthenticatedUserUseCase = getAuthenticatedUserUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
        this.changeUserPasswordUseCase = changeUserPasswordUseCase;
        this.forgotPasswordUseCase = forgotPasswordUseCase;
        this.resetPasswordUseCase = resetPasswordUseCase;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto userRequestDto, UriComponentsBuilder uriBuilder) {
        CreateUserCommand command = new CreateUserCommand(
                userRequestDto.name(),
                userRequestDto.fantasyName(),
                userRequestDto.email(),
                userRequestDto.password(),
                userRequestDto.phone(),
                userRequestDto.personType()
        );
        User userSaved = createUserUseCase.execute(command);
        URI uri = uriBuilder.path("/users/{id}").buildAndExpand(userSaved.getId()).toUri();
        return ResponseEntity.created(uri).body(UserMapper.toResponse(userSaved));

    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        String token = authenticateUserUseCase.execute(loginRequestDto.email(), loginRequestDto.password());
        return ResponseEntity.ok(new LoginResponseDto(token));
    }

    @PostMapping("/resend-confirmation")
    public ResponseEntity<Void> resendEmailConfirmation(@Valid @RequestBody ResendConfirmationEmailRequest request) {
        resendEmailConfirmationUseCase.execute(request.email());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/confirm")
    public ResponseEntity<Void> confirm(@RequestParam String token) {
        try {
            verifyEmailUseCase.execute(token);

            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(frontendBaseUrl + "/email-confirmed"))
                    .build();

        } catch (ExpiredTokenException e) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(frontendBaseUrl + "/email-expired"))
                    .build();
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> findUser(
            @AuthenticationPrincipal UserPrincipal user
    ) {
        User userSaved = getAuthenticatedUserUseCase.getAuthenticatedUser(user.getId());
        return ResponseEntity.ok(UserMapper.toResponse(userSaved));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponseDto> updateUser(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody UserUpdateDto dto
    ) {
        UpdateUserCommand command = new UpdateUserCommand(
                dto.name(),
                dto.fantasyName(),
                dto.email(),
                dto.phone()
        );

        User updateUser = updateUserProfileUseCase.updateUser(user.getId(), command);
        return ResponseEntity.ok(UserMapper.toResponse(updateUser));
    }

    @PatchMapping("me/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody UserChangePasswordDto dto
    ) {
        changeUserPasswordUseCase.changeUserPassword(user.getId(), dto.newPassword(), dto.oldPassword());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDto dto
    ) throws MessagingException {
        forgotPasswordUseCase.forgotPassword(dto.email());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(
        @Valid @RequestBody ResetPasswordRequestDto dto
    ) {
        resetPasswordUseCase.resetPassword(dto.token(), dto.password());
        return ResponseEntity.noContent().build();
    }
}
