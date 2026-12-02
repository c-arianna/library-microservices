package mentoring.acomi.assistantservice.infrastracture.errors;

import java.time.Instant;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import mentoring.acomi.assistantservice.application.errors.BookNotFound;
import mentoring.acomi.assistantservice.application.errors.InvalidUser;
import mentoring.acomi.assistantservice.application.errors.TraceIntegrationException;
import mentoring.acomi.assistantservice.application.errors.TraceNotFoundException;
import mentoring.acomi.assistantservice.application.errors.TraceSystemUnavailableException;
import mentoring.acomi.assistantservice.application.errors.UserNotFound;
import mentoring.acomi.sharedcorelibrary.model.ErrorResponse;

@RestControllerAdvice
public class ApplicationExceptionHandler {

	private final Logger logger = LogManager.getLogger(ApplicationExceptionHandler.class);;

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleValidationErorr(MethodArgumentNotValidException e) throws Exception {

		FieldError fieldError = e.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
		String message = fieldError != null ? fieldError.getDefaultMessage() : "Invalid data input";

		return buildErrorResponse("VALIDATION_ERROR", message, "VALIDATION_ERROR");
		
	}

	@ExceptionHandler(AuthorizationDeniedException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public ErrorResponse handleAccessDeniedErorr(AuthorizationDeniedException e) throws Exception {

		return buildErrorResponse("ACCESS_DENIED", "Invalid permission to access this resource", "SECURITY");

	}
		
	@ExceptionHandler(BookNotFound.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponse handleBookNotFoundError(BookNotFound e) throws Exception {
		return buildErrorResponse(e.getCode(), e.getMessage(), "APPLICATION_ERROR");
	}
	
	@ExceptionHandler(UserNotFound.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponse handleUserNotFoundError(UserNotFound e) throws Exception {
		return buildErrorResponse(e.getCode(), e.getMessage(), "RESOURCE_NOT_FOUND");
	}
	
	@ExceptionHandler(InvalidUser.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public ErrorResponse handleInvalidUserError(InvalidUser e) throws Exception {
		return buildErrorResponse(e.getCode(), e.getMessage(), "LOAN_INVALID_USER");
	}
	
	@ResponseStatus(HttpStatus.NOT_FOUND)
	@ExceptionHandler(TraceNotFoundException.class)
	public ErrorResponse handleTraceNotFoundException(TraceNotFoundException e) throws Exception {
		logger.error("Trace not found", e);
		return buildErrorResponse(e.getCode(), e.getMessage(), "TRACE_NOT_FOUND");
	}
	
	@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
	@ExceptionHandler(TraceSystemUnavailableException.class)
	public ErrorResponse handleTraceSystemUnavailableException(TraceSystemUnavailableException e) throws Exception {
		logger.error("Zipkin is unavailable", e);
		return buildErrorResponse(e.getCode(), e.getMessage(), "TRACE_SYSTEM_UNAVAILABLE");
	}
	
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	@ExceptionHandler(TraceIntegrationException.class)
	public ErrorResponse handleTraceIntegrationException(TraceIntegrationException e) throws Exception {
		logger.error("Zipkin integration error", e);
		return buildErrorResponse(e.getCode(), e.getMessage(), "TRACE_INTEGRATION_ERROR");
	}
	
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	@ExceptionHandler(Exception.class)
	public ErrorResponse handleGenericException(Exception e) throws Exception {

		logger.error("Unexpected exception, {}", e.getMessage(), e);

		String code = "INTERNAL_SERVER_ERROR";
		String message = "Generic error";
		String type = "INTERNAL_ERROR";

		return buildErrorResponse(code, message, type);

	}

	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	@ExceptionHandler(Throwable.class)
	public ErrorResponse handleThrowable(Throwable e) throws Exception {

		logger.error("Fatal error, {}", e.getMessage(), e);

		String code = "INTERNAL_SERVER_ERROR";
		String message = "Fatal Error";
		String type = "INTERNAL_ERROR";

		return new ErrorResponse(code, message, type, "book-service", Instant.now());

	}

	private ErrorResponse buildErrorResponse(String code, String message, String type) throws Exception {
		return new ErrorResponse(code, message, type, "assistant-service", Instant.now());
	}

}
