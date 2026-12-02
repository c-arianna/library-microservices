package mentoring.acomi.assistantservice.application.errors;

import lombok.Getter;

@Getter
public class TraceSystemUnavailableException extends RuntimeException {

	private static final long serialVersionUID = 1596882130539152235L;
	
	private final String code = "TRACE_SYSTEM_UNAVAILABLE";
	
	public TraceSystemUnavailableException(String message, Throwable cause) {
		super(message, cause);
	}

}
