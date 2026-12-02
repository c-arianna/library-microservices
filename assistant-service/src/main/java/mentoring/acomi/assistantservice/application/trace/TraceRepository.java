package mentoring.acomi.assistantservice.application.trace;

import java.util.List;

import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.model.TraceDetail;

public interface TraceRepository {
    List<TraceSummary> findRecentTraces(int limit);
	TraceDetail findByTraceId(String traceId);
}