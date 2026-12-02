package mentoring.acomi.assistantservice.application.errors;

import lombok.Getter;

@Getter
public class TraceNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 466969614933888849L;

	private final String code = "TRACE_NOT_FOUND";

	public TraceNotFoundException(String message, Throwable cause) {
		super(message, cause);
	}

}
