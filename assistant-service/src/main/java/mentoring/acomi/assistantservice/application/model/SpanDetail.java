package mentoring.acomi.assistantservice.application.model;

import java.time.Instant;

public record SpanDetail(String operation, String service, String kind, long duration, Instant timestamp) {
	
}