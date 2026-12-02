package mentoring.acomi.assistantservice.infrastructure.trace.model;

import java.time.Instant;
import java.util.Map;

public record ZipkinSpan(String traceId, String id, String parentId,String kind, String name, Long duration, LocalEndpoint localEndpoint, 
		Long timestamp, Map<String, String> tags) {

	public Instant instant() {
		return timestamp!=null ? Instant.ofEpochMilli(timestamp / 1000) : null;
	}

}
