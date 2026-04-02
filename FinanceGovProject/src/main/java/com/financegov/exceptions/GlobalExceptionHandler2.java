package com.financegov.exceptions;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;

@ControllerAdvice
public class GlobalExceptionHandler2 {

	// 🔹 AUDIT MODULE EXCEPTIONS
	@ExceptionHandler(AuditRecordNotFoundException.class)
	public ResponseEntity<ExceptionResponse> auditRecordNotFound(AuditRecordNotFoundException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AuditStatusConflictException.class)
	public ResponseEntity<ExceptionResponse> auditStatusConflict(AuditStatusConflictException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.CONFLICT);
	}

	// 🔹 COMPLIANCE MODULE EXCEPTIONS
	@ExceptionHandler(ComplianceNotFoundException.class)
	public ResponseEntity<ExceptionResponse> complianceNotFound(ComplianceNotFoundException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ComplianceStatusConflictException.class)
	public ResponseEntity<ExceptionResponse> complianceStatusConflict(ComplianceStatusConflictException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.CONFLICT);
	}

	@ExceptionHandler(ComplianceViolationException.class)
	public ResponseEntity<ExceptionResponse> complianceViolation(ComplianceViolationException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	// 🔹 PROGRAM MODULE EXCEPTIONS
	@ExceptionHandler(ProgramNotFoundException.class)
	public ResponseEntity<ExceptionResponse> programNotFound(ProgramNotFoundException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ProgramApplicationsNotFoundException.class)
	public ResponseEntity<ExceptionResponse> programApplicationsNotFound(ProgramApplicationsNotFoundException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(InvalidStatusException.class)
	public ResponseEntity<ExceptionResponse> invalidProgramStatus(InvalidStatusException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	// 🔹 SUBSIDY MODULE EXCEPTIONS
	@ExceptionHandler(SubsidyNotFoundException.class)
	public ResponseEntity<ExceptionResponse> subsidyNotFound(SubsidyNotFoundException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	// 🔹 TAX MODULE EXCEPTIONS
	@ExceptionHandler(InvalidResourceStatusException.class)
	public ResponseEntity<ExceptionResponse> invalidResourceStatus(InvalidResourceStatusException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	// 🔹 ALLOCATION MODULE EXCEPTIONS
	@ExceptionHandler(AllocationNotFoundException.class)
	public ResponseEntity<ExceptionResponse> allocationNotFound(AllocationNotFoundException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(InvalidAllocationStatusException.class)
	public ResponseEntity<ExceptionResponse> invalidAllocationStatus(InvalidAllocationStatusException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	// 🔹 ENTITY MODULE EXCEPTIONS
	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<ExceptionResponse> entityNotFound(EntityNotFoundException ex) {
		return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	// 🔹 GENERIC JACKSON / REQUEST PARSE EXCEPTIONS
	@ExceptionHandler(InvalidFormatException.class)
	public ResponseEntity<ExceptionResponse> invalidFormat(InvalidFormatException ex) {
		return buildResponse("Invalid input format: " + ex.getOriginalMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ExceptionResponse> jsonNotReadable(HttpMessageNotReadableException ex) {
		return buildResponse("Malformed JSON request or invalid data type", HttpStatus.BAD_REQUEST);
	}


	// 🔹 @Valid FIELD ERROR EXCEPTIONS
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {

		List<String> errors = ex.getBindingResult().getFieldErrors().stream()
				.map(err -> err.getField() + " : " + err.getDefaultMessage()).toList();

		Map<String, Object> body = new HashMap<>();
		body.put("errors", errors);
		body.put("statusCode", HttpStatus.BAD_REQUEST.value());
		body.put("dateOfException", LocalDate.now());

		return ResponseEntity.badRequest().body(body);
	}

	// 🔹 FALLBACK: ANY OTHER EXCEPTION
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ExceptionResponse> globalException(Exception ex) {
		return buildResponse("An unexpected internal error occurred. Please contact support.",
				HttpStatus.INTERNAL_SERVER_ERROR);
	}

	// 🔹 PRIVATE HELPER – CLEAN RESPONSE BUILDER
	private ResponseEntity<ExceptionResponse> buildResponse(String message, HttpStatus status) {
		ExceptionResponse exception = new ExceptionResponse(message, LocalDate.now(), status.value());
		return new ResponseEntity<>(exception, status);
	}
}