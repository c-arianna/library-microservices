package mentoring.acomi.assistantservice.application.dto;

import java.time.Instant;

public record TraceSummary(String traceId, String operation, String service, long duration, Instant timestamp) {
	
}