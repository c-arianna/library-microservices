package mentoring.acomi.assistantservice.application.context;

import java.util.List;
import java.util.Set;

import mentoring.acomi.assistantservice.application.model.SpanDetail;

public record TraceAnalysisContext(String traceId, long duration, Set<String> services, List<SpanDetail> spans) {

}

