package mentoring.acomi.assistantservice.application.model;

import java.util.List;
import java.util.Set;

public record TraceDetail(String traceId, long duration, Set<String> services, int serviceCount, List<SpanDetail> spans) {
	
}