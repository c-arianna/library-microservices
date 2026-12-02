package mentoring.acomi.assistantservice.application.dto;

import java.util.List;

public record TraceAnalysis(String summary, List<String> findings, List<String> recommendations) {
	
}
