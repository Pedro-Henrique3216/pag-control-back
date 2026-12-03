package com.pedrohenrique.pagcontrolback.model;

import com.pedrohenrique.pagcontrolback.ValueObjects.Email;
import com.pedrohenrique.pagcontrolback.ValueObjects.Phone;
import com.pedrohenrique.pagcontrolback.exceptions.UserDomainException;
import jakarta.persistence.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(length = 150, name = "fantasy_name")
    private String fantasyName;
    @Embedded
    @AttributeOverride(
            name = "value",
            column = @Column(name = "email", unique = true, nullable = false, length = 150)
    )
    private Email email;
    @Column(nullable = false)
    private String password;
    @Embedded
    @AttributeOverride(
            name = "value",
            column =  @Column(name = "phone", nullable = false, length = 15)
    )
    private Phone phone;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "person_type")
    private PersonType personType;
    @Column(nullable = false, name = "created_at")
    private LocalDateTime  createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;
    @Column(name = "last_confirmation_email_sent_at")
    private LocalDateTime lastConfirmationEmailSentAt;
    @Column(name = "attempts_confirmation_email_sent")
    private int attemptsConfirmationEmailSent;

    public User(
            String name,
            String fantasyName,
            String email,
            String password,
            String phone,
            PersonType personType
    ) {
        validateUser(name, fantasyName, password, personType);
        this.name = name;
        this.fantasyName = fantasyName;
        this.email = new Email(email);
        this.password = password;
        this.phone = new Phone(phone);
        this.personType = personType;
        this.createdAt = LocalDateTime.now();
        attemptsConfirmationEmailSent = 0;
    }

    public User() {
    }

    private void validatePersonType(PersonType personType, String fantasyName) {
        if (personType == null) {
            throw new UserDomainException("Person type cannot be null");
        }

        if (personType == PersonType.PF && fantasyName != null && !fantasyName.isBlank()) {
            throw new UserDomainException("Fantasy name must be null or blank for individuals (PF)");
        }

        if (personType == PersonType.PJ && (fantasyName == null || fantasyName.isBlank())) {
            throw new UserDomainException("Fantasy name cannot be null or blank for companies (PJ)");
        }
    }

    private void validateUser(String name, String fantasyName, String password, PersonType personType) {
        if (name == null || name.trim().isEmpty()) {
            throw new UserDomainException("Name cannot be null or empty");
        }

        validatePassword(password);

        validatePersonType(personType, fantasyName);
    }

    private void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new UserDomainException("Password cannot be null or empty");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFantasyName() {
        return fantasyName;
    }

    public Email getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Phone getPhone() {
        return phone;
    }

    public PersonType getPersonType() {
        return personType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getLastConfirmationEmailSentAt() {
        return lastConfirmationEmailSentAt;
    }

    public int getAttemptsConfirmationEmailSent() {
        return attemptsConfirmationEmailSent;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setPassword(String password) {
        validatePassword(password);
        this.password = password;
        this.updatedAt = LocalDateTime.now();
    }

    public void verifyEmail() {
       emailVerified = true;
    }

    public boolean canResendConfirmationEmail(Clock clock) {
        if(emailVerified) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now(clock);

        return attemptsConfirmationEmailSent < 3
                || lastConfirmationEmailSentAt == null
                || !now.isBefore(lastConfirmationEmailSentAt.plusMinutes(10));
    }

    public void registerConfirmationEmailSent(Clock clock) {
        if (attemptsConfirmationEmailSent >= 3) {
            attemptsConfirmationEmailSent = 0;
        }

        LocalDateTime now = LocalDateTime.now(clock);
        if (attemptsConfirmationEmailSent == 0) {
            lastConfirmationEmailSentAt = now;
        }

        attemptsConfirmationEmailSent++;
    }

    public void updateProfile(
            String name,
            String fantasyName,
            String email,
            String phone
    ) {
        if (name == null || name.isBlank()) {
            throw new UserDomainException("Name cannot be null or empty");
        }

        validatePersonType(personType, fantasyName);

        this.name = name;
        this.fantasyName = fantasyName;
        if (!this.email.value().equalsIgnoreCase(email)){
            this.emailVerified = false;
        }
        this.email = new Email(email);
        this.phone = new Phone(phone);
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
