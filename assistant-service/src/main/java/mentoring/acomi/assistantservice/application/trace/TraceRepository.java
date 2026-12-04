package mentoring.acomi.assistantservice.application.trace;

import java.util.List;

import mentoring.acomi.assistantservice.application.dto.TraceDetail;
import mentoring.acomi.assistantservice.application.dto.TraceSummary;

public interface TraceRepository {
    List<TraceSummary> findRecentTraces(int limit);
	TraceDetail findByTraceId(String traceId);
	TraceDetail findRelevantSpansByTraceId(String traceId);
}