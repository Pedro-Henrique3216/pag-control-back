package com.pedrohenrique.pagcontrolback.controllers;

import com.pedrohenrique.pagcontrolback.config.security.TokenService;
import com.pedrohenrique.pagcontrolback.dtos.request.LoginRequestDto;
import com.pedrohenrique.pagcontrolback.dtos.request.UserRequestDto;
import com.pedrohenrique.pagcontrolback.model.PersonType;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.repositories.UserRepository;
import com.pedrohenrique.pagcontrolback.services.EmailService;
import com.pedrohenrique.pagcontrolback.services.OneTimeTokenService;
import io.restassured.RestAssured;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UserControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private OneTimeTokenService oneTimeTokenService;

    @MockitoBean
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        RestAssured.basePath = "/api/users";
    }

    @Nested
    class SignIn {

        @Nested
        class Success {

            @Test
            void shouldCreateUserSuccessfully() {

                UserRequestDto request = new UserRequestDto(
                        "John Doe",
                        "JD Supplies",
                        "testeCreateSuccess@gmail.com",
                        "12345678Ab@",
                        "(11)92222-3333",
                        PersonType.PJ
                );

                var response = RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/sign-up")
                        .then()
                        .statusCode(201)
                        .extract()
                        .response();

                assertEquals("John Doe", response.path("name"));
                assertEquals("JD Supplies", response.path("fantasy_name"));
            }
        }

        @Nested
        class Errors {

            @Test
            void shouldReturn400WhenInvalidFields() {

                UserRequestDto request = new UserRequestDto(
                        "Jane Doe",
                        "JD Supplies",
                        "invalid-email",
                        "12345678",
                        "92222-3333",
                        PersonType.PJ
                );

                var response = RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/sign-up")
                        .then()
                        .statusCode(400)
                        .extract()
                        .response();

                List<String> errors = response.path("errors");

                assertNotNull(errors);
                assertTrue(errors.contains("Email not valid"));
                assertTrue(errors.contains(
                        "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character"
                ));
                assertTrue(errors.contains("Phone not valid"));
            }

            @Test
            void shouldReturn400WhenUserAlreadyExists() {

                UserRequestDto request = new UserRequestDto(
                        "John Doe",
                        "JD Supplies",
                        "testeCreate@gmail.com",
                        "12345678Ab@",
                        "(11)92222-3333",
                        PersonType.PJ
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/sign-up")
                        .then()
                        .statusCode(201);

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/sign-up")
                        .then()
                        .statusCode(400);
            }
        }
    }

    @Nested
    class Login {

        @Nested
        class Success {

            @Test
            void shouldLoginSuccessfully() {

                User user = new User(
                        "John Doe",
                        "JD Supplies",
                        "testeLogin@gmail.com",
                        bCryptPasswordEncoder.encode("12345678Ab@"),
                        "(11)92222-3333",
                        PersonType.PJ
                );

                user.verifyEmail();
                userRepository.save(user);

                LoginRequestDto login = new LoginRequestDto(
                        "testeLogin@gmail.com",
                        "12345678Ab@"
                );

                String token = RestAssured.given()
                        .contentType("application/json")
                        .body(login)
                        .when()
                        .post("/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("token");

                assertNotNull(token);
            }
        }

        @Nested
        class Errors {

            @Test
            void shouldReturn400WhenEmailIsInvalid() {

                LoginRequestDto login = new LoginRequestDto(
                        "invalid-email",
                        "12345678Ab@"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(login)
                        .when()
                        .post("/login")
                        .then()
                        .statusCode(400);
            }

            @Test
            void shouldReturn401WhenCredentialsAreInvalid() {

                User user = new User(
                        "John Doe",
                        "JD Supplies",
                        "testeError@gmail.com",
                        bCryptPasswordEncoder.encode("12345678Ab@"),
                        "(11)92222-3333",
                        PersonType.PJ
                );

                user.verifyEmail();
                userRepository.save(user);

                LoginRequestDto login = new LoginRequestDto(
                        "testeError@gmail.com",
                        "senhaerrada"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(login)
                        .when()
                        .post("/login")
                        .then()
                        .statusCode(401);
            }

            @Test
            void shouldReturn403WhenEmailIsNotVerified() {

                User user = new User(
                        "John Doe",
                        "JD Supplies",
                        "testeNotVerified@gmail.com",
                        bCryptPasswordEncoder.encode("12345678Ab@"),
                        "(11)92222-3333",
                        PersonType.PJ
                );

                userRepository.save(user);

                LoginRequestDto login = new LoginRequestDto(
                        "testeNotVerified@gmail.com",
                        "12345678Ab@"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(login)
                        .when()
                        .post("/login")
                        .then()
                        .statusCode(403);
            }
        }
    }

    @Nested
    class ResendConfirmation {

        @Nested
        class Success {

            @Test
            void shouldResendConfirmationEmailSuccessfully() {

                User user = new User(
                        "Pedro",
                        null,
                        "pedro@gmail.com",
                        bCryptPasswordEncoder.encode("12345678Ab@"),
                        "(11)99999-9999",
                        PersonType.PF
                );

                userRepository.save(user);

                var body = Map.of(
                        "email", "pedro@gmail.com"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(body)
                        .when()
                        .post("/resend-confirmation")
                        .then()
                        .statusCode(200);
            }

            @Test
            void shouldReturn200WhenUserDoesNotExist() {

                var body = Map.of(
                        "email", "naoexiste@gmail.com"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(body)
                        .when()
                        .post("/resend-confirmation")
                        .then()
                        .statusCode(200);
            }
        }

        @Nested
        class Errors {

            @Test
            void shouldReturn400WhenEmailIsInvalid() {

                var body = Map.of(
                        "email", "email-invalido"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(body)
                        .when()
                        .post("/resend-confirmation")
                        .then()
                        .statusCode(400);
            }

            @Test
            void shouldReturn429WhenResendLimitIsExceeded() {

                User user = new User(
                        "Pedro",
                        null,
                        "pedroErro429@gmail.com",
                        bCryptPasswordEncoder.encode("12345678Ab@"),
                        "(11)99999-9999",
                        PersonType.PF
                );

                userRepository.save(user);

                var body = Map.of(
                        "email", "pedroErro429@gmail.com"
                );

                resendConfirmationEmail(user.getEmail().value());
                resendConfirmationEmail(user.getEmail().value());
                resendConfirmationEmail(user.getEmail().value());

                RestAssured.given()
                        .contentType("application/json")
                        .body(body)
                        .when()
                        .post("/resend-confirmation")
                        .then()
                        .statusCode(429);
            }
        }

        private void resendConfirmationEmail(String email) {
            RestAssured.given()
                    .contentType("application/json")
                    .body(Map.of("email", email))
                    .when()
                    .post("/resend-confirmation");
        }
    }

    @Nested
    class ConfirmEmail {

        @Nested
        class Success {

            @Test
            void shouldRedirectToSuccessPageWhenEmailIsConfirmed() {

                User user = new User(
                        "Pedro",
                        null,
                        "testeConfirmEmail@gmail.com",
                        bCryptPasswordEncoder.encode("12345678Ab@"),
                        "(11)99999-9999",
                        PersonType.PF
                );

                userRepository.save(user);

                String token = tokenService.generateTokenToEmailConfirmation(
                        user.getId()
                );

                RestAssured.given()
                        .redirects().follow(false)
                        .queryParam("token", token)
                        .when()
                        .get("/confirm")
                        .then()
                        .statusCode(302)
                        .header("Location", "http://localhost:3000/email-confirmed");
            }
        }

        @Nested
        class Errors {

            @Test
            void shouldRedirectToInvalidPageWhenTokenIsInvalid() {

                RestAssured.given()
                        .redirects().follow(false)
                        .queryParam("token", "invalid-token")
                        .when()
                        .get("/confirm")
                        .then()
                        .statusCode(302)
                        .header("Location", "http://localhost:3000/email-invalid");
            }
        }
    }

    @Nested
    class AuthenticatedUser {

        @Nested
        class GetProfile {

            @Test
            void shouldGetAuthenticatedUserSuccessfully() {

                User user = createVerifiedUser();
                String token = loginAndGetToken(user);

                var response = RestAssured.given()
                        .auth()
                        .oauth2(token)
                        .when()
                        .get("/me")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

                assertEquals(user.getId().toString(), response.path("id"));
                assertEquals(user.getName(), response.path("name"));
                assertEquals(user.getEmail().value(), response.path("email"));
                assertEquals(user.getPhone().value(), response.path("phone"));
                assertEquals("PF", response.path("person_type"));
                assertNull(response.path("fantasy_name"));
                assertNull(response.path("password"));
            }

            @Test
            void shouldReturn401WhenUserIsNotAuthenticated() {

                RestAssured.given()
                        .when()
                        .get("/me")
                        .then()
                        .statusCode(401);
            }
        }

        @Nested
        class UpdateProfile {

            @Test
            void shouldUpdateAuthenticatedUserSuccessfully() {

                User user = createVerifiedUser();
                String token = loginAndGetToken(user);

                String updatedEmail = "updated-" + UUID.randomUUID() + "@gmail.com";

                Map<String, Object> request = new HashMap<>();
                request.put("name", "Pedro Henrique Atualizado");
                request.put("fantasy_name", null);
                request.put("email", updatedEmail);
                request.put("phone", "(11)98888-7777");

                var response = RestAssured.given()
                        .auth()
                        .oauth2(token)
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .patch("/me")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

                assertEquals(user.getId().toString(), response.path("id"));
                assertEquals("Pedro Henrique Atualizado", response.path("name"));
                assertEquals(updatedEmail, response.path("email"));
                assertEquals("11988887777", response.path("phone"));
                assertEquals("PF", response.path("person_type"));
                assertNull(response.path("fantasy_name"));

                User updatedUser = userRepository.findById(user.getId())
                        .orElseThrow();

                assertEquals("Pedro Henrique Atualizado", updatedUser.getName());
                assertEquals(updatedEmail, updatedUser.getEmail().value());
                assertEquals("11988887777", updatedUser.getPhone().value());
            }

            @Test
            void shouldReturn401WhenUserIsNotAuthenticated() {

                Map<String, Object> request = new HashMap<>();
                request.put("name", "Pedro Atualizado");
                request.put("fantasy_name", null);
                request.put("email", "updated@gmail.com");
                request.put("phone", "1198888-7777");

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .patch("/me")
                        .then()
                        .statusCode(401);
            }

            @Test
            void shouldReturn400WhenRequestHasInvalidFields() {

                User user = createVerifiedUser();
                String token = loginAndGetToken(user);

                Map<String, Object> request = new HashMap<>();
                request.put("name", "");
                request.put("fantasy_name", null);
                request.put("email", "email-invalido");
                request.put("phone", "123");

                RestAssured.given()
                        .auth()
                        .oauth2(token)
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .patch("/me")
                        .then()
                        .statusCode(400);
            }
        }

        @Nested
        class ChangePassword {

            @Test
            void shouldChangePasswordSuccessfully() {

                User user = createVerifiedUser();
                String token = loginAndGetToken(user);

                Map<String, String> request = Map.of(
                        "old_password", "12345678Ab@",
                        "new_password", "NewPassword123@"
                );

                RestAssured.given()
                        .auth()
                        .oauth2(token)
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .patch("/me/password")
                        .then()
                        .statusCode(204);

                User updatedUser = userRepository.findById(user.getId())
                        .orElseThrow();

                assertTrue(
                        bCryptPasswordEncoder.matches(
                                "NewPassword123@",
                                updatedUser.getPassword()
                        )
                );
            }

            @Test
            void shouldReturn401WhenUserIsNotAuthenticated() {

                Map<String, String> request = Map.of(
                        "old_password", "12345678Ab@",
                        "new_password", "NewPassword123@"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .patch("/me/password")
                        .then()
                        .statusCode(401);
            }

            @Test
            void shouldReturn400WhenOldPasswordIsInvalid() {

                User user = createVerifiedUser();
                String token = loginAndGetToken(user);

                Map<String, String> request = Map.of(
                        "old_password", "WrongPassword123@",
                        "new_password", "NewPassword123@"
                );

                RestAssured.given()
                        .auth()
                        .oauth2(token)
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .patch("/me/password")
                        .then()
                        .statusCode(400);
            }

            @Test
            void shouldReturn400WhenRequestHasInvalidFields() {

                User user = createVerifiedUser();
                String token = loginAndGetToken(user);

                Map<String, String> request = Map.of(
                        "old_password", " ",
                        "new_password", "123"
                );

                RestAssured.given()
                        .auth()
                        .oauth2(token)
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .patch("/me/password")
                        .then()
                        .statusCode(400);
            }
        }
    }

    @Nested
    class ForgotPassword {

        @Nested
        class Success {

            @Test
            void shouldReturn204WhenEmailExists() throws MessagingException {

                User user = createVerifiedUser();

                Map<String, String> request = Map.of(
                        "email", user.getEmail().value()
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/forgot-password")
                        .then()
                        .statusCode(204);

                verify(emailService)
                        .sendForgotPasswordEmail(
                                eq(user.getEmail().value()),
                                anyString()
                        );
            }

            @Test
            void shouldReturn204WhenEmailDoesNotExist() {

                Map<String, String> request = Map.of(
                        "email", "nonexistent-" + UUID.randomUUID() + "@gmail.com"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/forgot-password")
                        .then()
                        .statusCode(204);
            }
        }

        @Nested
        class Errors {

            @Test
            void shouldReturn400WhenEmailIsInvalid() {

                Map<String, String> request = Map.of(
                        "email", "invalid-email"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/forgot-password")
                        .then()
                        .statusCode(400);

                verifyNoInteractions(emailService);
            }

            @Test
            void shouldReturn400WhenEmailIsBlank() {

                Map<String, String> request = Map.of(
                        "email", " "
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/forgot-password")
                        .then()
                        .statusCode(400);

                verifyNoInteractions(emailService);
            }
        }
    }

    @Nested
    class ResetPassword {

        @Nested
        class Success {

            @Test
            void shouldResetPasswordSuccessfully() {

                User user = createVerifiedUser();

                String token = tokenService.generateTokenToForgotPassword(
                        user.getEmail().value()
                );

                oneTimeTokenService.register(
                        token,
                        TokenType.FORGOT_PASSWORD
                );

                Map<String, String> request = Map.of(
                        "token", token,
                        "password", "NewPassword123@"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/reset-password")
                        .then()
                        .statusCode(204);

                User updatedUser = userRepository.findById(user.getId())
                        .orElseThrow();

                assertTrue(
                        bCryptPasswordEncoder.matches(
                                "NewPassword123@",
                                updatedUser.getPassword()
                        )
                );
            }

            @Test
            void shouldNotAllowTokenToBeUsedMoreThanOnce() {

                User user = createVerifiedUser();

                String token = tokenService.generateTokenToForgotPassword(
                        user.getEmail().value()
                );

                oneTimeTokenService.register(
                        token,
                        TokenType.FORGOT_PASSWORD
                );

                Map<String, String> request = Map.of(
                        "token", token,
                        "password", "NewPassword123@"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/reset-password")
                        .then()
                        .statusCode(204);

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/reset-password")
                        .then()
                        .statusCode(401);

                User updatedUser = userRepository.findById(user.getId())
                        .orElseThrow();

                assertTrue(
                        bCryptPasswordEncoder.matches(
                                "NewPassword123@",
                                updatedUser.getPassword()
                        )
                );
            }
        }

        @Nested
        class Errors {

            @Test
            void shouldReturn401WhenTokenIsInvalid() {

                Map<String, String> request = Map.of(
                        "token", "invalid-token",
                        "password", "NewPassword123@"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/reset-password")
                        .then()
                        .statusCode(401);
            }

            @Test
            void shouldReturn400WhenTokenIsBlank() {

                Map<String, String> request = Map.of(
                        "token", " ",
                        "password", "NewPassword123@"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/reset-password")
                        .then()
                        .statusCode(400);
            }

            @Test
            void shouldReturn400WhenPasswordIsInvalid() {

                User user = createVerifiedUser();

                String token = tokenService.generateTokenToForgotPassword(
                        user.getEmail().value()
                );

                oneTimeTokenService.register(
                        token,
                        TokenType.FORGOT_PASSWORD
                );

                Map<String, String> request = Map.of(
                        "token", token,
                        "password", "123"
                );

                RestAssured.given()
                        .contentType("application/json")
                        .body(request)
                        .when()
                        .post("/reset-password")
                        .then()
                        .statusCode(400);
            }
        }
    }

    private User createVerifiedUser() {

        String email = "user-" + UUID.randomUUID() + "@gmail.com";

        User user = new User(
                "Pedro Henrique",
                null,
                email,
                bCryptPasswordEncoder.encode("12345678Ab@"),
                "(11)99999-9999",
                PersonType.PF
        );

        user.verifyEmail();

        return userRepository.save(user);
    }

    private String loginAndGetToken(User user) {

        LoginRequestDto login = new LoginRequestDto(
                user.getEmail().value(),
                "12345678Ab@"
        );

        return RestAssured.given()
                .contentType("application/json")
                .body(login)
                .when()
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
