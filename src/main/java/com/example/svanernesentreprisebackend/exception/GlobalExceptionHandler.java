package com.example.svanernesentreprisebackend.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    // NOT FOUND exceptions

    @ExceptionHandler(JobTypeNotFoundException.class)
    public ResponseEntity<String> handleJobTypeNotFound(JobTypeNotFoundException exception){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(EstimateNotFoundException.class)
    public ResponseEntity<String> handleEstimateNotFound(EstimateNotFoundException exception){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(InquiryNotFoundException.class)
    public ResponseEntity<String> handleInquiryNotFound(InquiryNotFoundException exception){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(ReferenceNotFoundException.class)
    public ResponseEntity<String> handleReferenceNotFound(ReferenceNotFoundException exception){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    // BAD REQUEST exceptions

    // For mange billeder, for store billeder eller filer der ikke er billeder
    @ExceptionHandler(InvalidAttachmentException.class)
    public ResponseEntity<String> handleInvalidAttachment(InvalidAttachmentException exception){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }


    // CONFLICT exceptions

    @ExceptionHandler(EmailAlreadyInUseException.class)
    public ResponseEntity<String> handleEmailAlreadyInUse(EmailAlreadyInUseException exception){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(EstimateAlreadyInUseException.class)
    public ResponseEntity<String> handleEstimateAlreadyInUse(EstimateAlreadyInUseException exception){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }


    // SPRING EXCEPTIONS

    //Handler de validations vi har i vores DTO klasse, som bliver valideret med @Valid annotationen i controller
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException exception){
        String message = exception.getBindingResult().getFieldError().getDefaultMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
    }

    // Spring afviser selv filer over 10 MB (se application.properties), før de når vores kode
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> handleMaxUploadSize(MaxUploadSizeExceededException exception){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Billederne er for store. Hvert billede må højst være 10 MB.");
    }

    // Når der kaldes en adresse der ikke findes
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<String> handleNoResourceFound(NoResourceFoundException exception){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Siden findes ikke.");
    }

    // Når body ikke kan læses (fx request er tom eller JSON er ugyldig)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleHttpMessageNotReadable(HttpMessageNotReadableException exception){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ugyldig forespørgsel. Tjek at alting er udfyldt korrekt.");
    }

    // Generic catch all (Ingen gyldig handler fundet)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneric(Exception exception){
        log.error("Uventet fejl", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Der opstod en uventet fejl. Prøv igen senere.");
    }

}
