package mentoring.acomi.assistantservice.application.dto;

import java.util.List;
import java.util.Set;

import mentoring.acomi.assistantservice.application.model.SpanDetail;

public record TraceDetail(String traceId, long duration, Set<String> services, int serviceCount, List<SpanDetail> spans) {
	
}