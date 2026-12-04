package mentoring.acomi.assistantservice.application.services.trace;

import java.util.List;

import org.springframework.stereotype.Service;

import mentoring.acomi.assistantservice.application.context.TraceAnalysisContext;
import mentoring.acomi.assistantservice.application.dto.TraceAnalysis;
import mentoring.acomi.assistantservice.application.dto.TraceDetail;
import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.trace.TraceRepository;

@Service
public class TraceService {

	private final TraceRepository repository;
	private final TraceAnalyzer aiService;

	public TraceService(TraceRepository repository, TraceAnalyzer aiService) {
		this.repository = repository;
		this.aiService = aiService;
	}

	public List<TraceSummary> getTraces() {
		return repository.findRecentTraces(50);
	}

	public TraceDetail getTraceDetail(String traceId) {
		return repository.findByTraceId(traceId);
	}

	public TraceAnalysis analyzeTrace(String traceId) {
		
		TraceDetail trace = repository.findRelevantSpansByTraceId(traceId);
		TraceAnalysisContext context = buildTraceAnalysisContext(trace);
		return aiService.analyzeTraceContext(context);
	}
	
	private TraceAnalysisContext buildTraceAnalysisContext(TraceDetail trace) {

        return new TraceAnalysisContext(
                trace.traceId(),
                trace.duration(),
                trace.services(),
                trace.spans());
	}
	
}
