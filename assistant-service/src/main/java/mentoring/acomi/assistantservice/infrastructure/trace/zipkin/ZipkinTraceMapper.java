package mentoring.acomi.assistantservice.infrastructure.trace.zipkin;

import java.util.Optional;

import org.springframework.stereotype.Component;

import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.infrastructure.trace.model.ZipkinSpan;

@Component
public class ZipkinTraceMapper {

	public TraceSummary toSummary(ZipkinSpan span) {
		return new TraceSummary(span.traceId(), getOperation(span), getServiceName(span), span.duration() / 1000, span.instant());
	}

	private String getServiceName(ZipkinSpan span) {
		return span.localEndpoint() != null ? span.localEndpoint().serviceName() : "unknown";
	}
	
	private String getOperation(ZipkinSpan span) {

	    if (span.tags() == null || span.tags().isEmpty()) {
	        return span.name();
	    }

	    String method = Optional.ofNullable(span.tags().get("method")).orElse(span.tags().get("http.method"));

	    String uri = Optional.ofNullable(span.tags().get("http.url")).filter(value -> !"UNKNOWN".equalsIgnoreCase(value))
	                    .orElseGet(() -> 
	                            Optional.ofNullable(span.tags().get("uri"))
	                                    .filter(value -> !"UNKNOWN".equalsIgnoreCase(value))
	                                    .orElse(null));
	       
	    if (method != null && uri != null) {
	        return String.format("%s %s", method, uri);
	    }

	    return span.name();
	}

}
