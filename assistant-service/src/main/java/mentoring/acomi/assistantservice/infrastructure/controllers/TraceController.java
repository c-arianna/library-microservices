package mentoring.acomi.assistantservice.infrastructure.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import mentoring.acomi.assistantservice.application.dto.TraceAnalysis;
import mentoring.acomi.assistantservice.application.dto.TraceDetail;
import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.services.trace.TraceService;

@RestController
@RequestMapping("/traces")
public class TraceController {

	private final TraceService service;

	public TraceController(TraceService service) {
		this.service = service;
	}

	@GetMapping
	public List<TraceSummary> getTraces() {
		return service.getTraces();
	}
	
	@GetMapping("/{traceId}")
	public TraceDetail getTraceDetail(@PathVariable String traceId) {
	    return service.getTraceDetail(traceId);
	}
	
	@PostMapping("/{traceId}/analysis")
	public TraceAnalysis analyzeTrace(@PathVariable String traceId){
		return service.analyzeTrace(traceId);
	}
}
