package mentoring.acomi.assistantservice.infrastructure.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.model.TraceDetail;
import mentoring.acomi.assistantservice.application.services.trace.TraceService;

@RestController
@RequestMapping("/traces")
public class TraceController {

	private final TraceService service;

	public TraceController(TraceService service) {
		this.service = service;
	}

	@GetMapping
	public List<TraceSummary> traces() {
		return service.traces();
	}
	
	@GetMapping("/{traceId}")
	public TraceDetail trace(@PathVariable String traceId) {
	    return service.trace(traceId);
	}
}
