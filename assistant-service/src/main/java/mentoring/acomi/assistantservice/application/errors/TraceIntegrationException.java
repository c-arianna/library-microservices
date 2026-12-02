package mentoring.acomi.assistantservice.application.errors;

import lombok.Getter;

@Getter
public class TraceIntegrationException extends RuntimeException {

	private static final long serialVersionUID = -5809870728539397360L;
	
	private final String code = "TRACE_INTEGRATION_ERROR";
	
	public TraceIntegrationException(String message, Throwable cause) {
		super(message, cause);
	}
	
	public TraceIntegrationException(String message) {
        super(message);
    }

}
