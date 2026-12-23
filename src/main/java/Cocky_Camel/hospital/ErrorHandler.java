package Cocky_Camel.hospital;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import Cocky_Camel.hospital.NurseDtos.ErrorResponse;

/** Todos los errores salen como {"message": "..."}. */
@RestControllerAdvice
public class ErrorHandler {

	@ExceptionHandler
	ResponseEntity<ErrorResponse> status(ResponseStatusException e) {
		return ResponseEntity.status(e.getStatusCode()).body(new ErrorResponse(e.getReason()));
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ErrorResponse invalid(MethodArgumentNotValidException e) {
		return new ErrorResponse(e.getBindingResult().getAllErrors().get(0).getDefaultMessage());
	}

	@ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class })
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ErrorResponse unreadable() {
		return new ErrorResponse("Los datos enviados no son válidos.");
	}
}
