package com.pedrohenrique.pagcontrolback.config.exceptions;

import com.pedrohenrique.pagcontrolback.exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    @ExceptionHandler({
            EmailAlreadyInUseException.class,
            ExpenseDateInTheFutureException.class,
            DateRequiredException.class,
            InstallmentDueDateBeforeExpenseDateException.class,
            InstallmentDueDateRequiredException.class,
            InstallmentRequiredException.class,
            InstallmentsRequiredForPaymentTypeException.class,
            InvalidInstallmentAmountException.class,
            InvalidInstallmentDueDateForPaymentTypeException.class,
            InvalidInstallmentDueInDaysException.class,
            MultipleInstallmentsNotAllowedForPaymentTypeException.class,
            UserDomainException.class,
            PaymentTypeRequiredException.class,
            InvalidAmountException.class,
            InvalidSupplierCnpjException.class,
            SupplierNameRequiredException.class,
            SupplierRequiredException.class,
            UserIdRequiredException.class,
            UserRequiredException.class,
            FutureMonthNotAllowedException.class,
            CreateCategoryCommandRequiredException.class,
            CategoryTypeInvalidException.class,
            CategoryNameInvalidException.class,
            CreateExpenseCommandRequiredException.class,
            CreateSupplierCommandRequiredException.class,
            CreateIncomeCommandRequiredException.class,
            CategoryRequiredException.class,
            DescriptionRequiredException.class,
            InvalidInstallmentFilterException.class,
            RecurrenceTypeRequiredException.class,
            RecurrenceIntervalException.class,
            InvalidRecurrenceEndDateException.class,
            InvalidRecurrenceEndDateException.class,
            CreditCardRequiredException.class,
            CreditLimitExceededException.class,
            InvalidCreditCardClosingDayException.class,
            InvalidCreditCardDueDayException.class,
            InvalidCreditCardNameException.class,
            InvalidCreditLimitException.class,
            InvalidInstallmentNumberException.class,
            InvalidPaymentTypeException.class,
            InvalidTotalInstallmentsException.class,
            RecurrenceDayException.class,
            StartDateRequiredException.class,
            IllegalArgumentException.class,
            UpdateInstallmentException.class,
            InvalidPasswordException.class,
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<HandleExceptionInternalDto> handleException(RuntimeException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.BAD_REQUEST.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<HandleExceptionInternalDto> handleValidationException(MethodArgumentNotValidException ex){
        List<String> errors = ex.getBindingResult().getFieldErrors()
                .stream().map(FieldError::getDefaultMessage).toList();
        HandleExceptionInternalDto errorsDto = new HandleExceptionInternalDto(
                errors,
                HttpStatus.BAD_REQUEST.value(),
                LocalDateTime.now()
        );
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(errorsDto);
    }

    @ExceptionHandler({
            SupplierNotFoundException.class,
            InstallmentNotFoundException.class,
            CategoryNotFoundException.class,
            CreditCardNotFoundException.class,
            ExpenseNotFoundException.class,
            IncomeNotFoundException.class,
            RecurringExpenseNotFoundException.class,
    })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<HandleExceptionInternalDto> handleNotFoundException(RuntimeException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.NOT_FOUND.value(), LocalDateTime.now()));
    }

    @ExceptionHandler({
            SupplierAlreadyExistsWithCnpjException.class,
            InstallmentAlreadyPaidException.class,
            CategoryAlreadyExistsException.class,
            InstallmentsAlreadyGeneratedException.class,
    })
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<HandleExceptionInternalDto> handleConflictException(RuntimeException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.CONFLICT.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<HandleExceptionInternalDto> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {

        String paramName = ex.getName();
        String requiredType = ex.getRequiredType() != null
                ? ex.getRequiredType().getSimpleName()
                : "unknown";

        String message = "Invalid value for parameter '" + paramName +
                "'. Expected type: " + requiredType;

        HandleExceptionInternalDto error = new HandleExceptionInternalDto(
                List.of(message),
                HttpStatus.BAD_REQUEST.value(),
                LocalDateTime.now()
        );
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler({
            InstallmentAccessDeniedException.class,
            EmailNotVerifiedException.class,
    })
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<HandleExceptionInternalDto> handleAccessDeniedException(RuntimeException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.FORBIDDEN.value(), LocalDateTime.now()));
    }

    @ExceptionHandler({
            BadCredentialsException.class,
            InvalidTokenException.class,
            UserNotFoundException.class,
            ExpiredTokenException.class,
    })
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<HandleExceptionInternalDto> handleUnauthorizedException(RuntimeException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.UNAUTHORIZED.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(InvalidConfirmationTokenException.class)
    public ResponseEntity<Void> handleInvalidConfirmationTokenException(InvalidConfirmationTokenException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(frontendBaseUrl + "/email-invalid"))
                .build();
    }

    @ExceptionHandler(ResendConfirmationLimitException.class)
    public ResponseEntity<HandleExceptionInternalDto> handleResendConfirmationLimitException(ResendConfirmationLimitException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.TOO_MANY_REQUESTS.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(TokenGenerationException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<HandleExceptionInternalDto> handleTokenGeneration(TokenGenerationException ex) {
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(CreditCardInactiveException.class)
    public ResponseEntity<HandleExceptionInternalDto> handleCreditCardInactiveException(CreditCardInactiveException ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.unprocessableContent().body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.UNPROCESSABLE_CONTENT.value(), LocalDateTime.now()));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<HandleExceptionInternalDto> handleGenericException(Exception ex){
        logger.error(ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(new HandleExceptionInternalDto(List.of(ex.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR.value(), LocalDateTime.now()));
    }
}
