package mentoring.acomi.assistantservice.application.services.trace;

import java.util.List;

import org.springframework.stereotype.Service;

import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.model.TraceDetail;
import mentoring.acomi.assistantservice.application.trace.TraceRepository;

@Service
public class TraceService {
	
	private final TraceRepository repository;
	
	public TraceService(TraceRepository repository) {
		this.repository = repository;
	}
	
	public List<TraceSummary> traces() {
		return repository.findRecentTraces(50);
	}

	public TraceDetail trace(String traceId) {
		return repository.findByTraceId(traceId);
	}
}
