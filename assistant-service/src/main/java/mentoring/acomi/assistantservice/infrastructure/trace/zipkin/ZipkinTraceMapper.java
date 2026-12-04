package mentoring.acomi.assistantservice.infrastructure.trace.zipkin;

import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Component;

import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.model.SpanDetail;
import mentoring.acomi.assistantservice.infrastructure.trace.model.ZipkinSpan;

@Component
public class ZipkinTraceMapper {

	private static final Set<String> IGNORED_SPANS = Set.of(
		    "security filterchain before",
		    "security filterchain after",
		    "authorize exchange",
		    "authorize request",
		    "authorize method",
		    "authenticate bearertoken",
		    "secured request",
		    "tool _calling ",
		    "call",
		    "spring_ai chat_client"
		);
	
	public TraceSummary toSummary(ZipkinSpan span) {
		return new TraceSummary(span.traceId(), getOperation(span), getServiceName(span), getDuration(span), span.instant());
	}

	public SpanDetail toDetail(ZipkinSpan span) {
		return new SpanDetail(span.id(), span.parentId(), getOperation(span), getServiceName(span), getKind(span), getDuration(span), span.instant());
	}

	private String getKind(ZipkinSpan span) {
		 return span.kind() != null ? span.kind() : "INTERNAL";
	}

	private long getDuration(ZipkinSpan span) {
		return span.duration() != null ? span.duration() / 1000 : 0;
	}

	private String getServiceName(ZipkinSpan span) {
		return span.localEndpoint() != null ? span.localEndpoint().serviceName() : "unknown";
	}
	
	private String getOperation(ZipkinSpan span) {

	    if (span.tags() == null || span.tags().isEmpty()) {
	        return getOperation(span.name());
	    }

	    String method = Optional.ofNullable(span.tags().get("method")).orElse(span.tags().get("http.method"));

	    String uri = Optional.ofNullable(span.tags().get("http.url")).filter(value -> !"UNKNOWN".equalsIgnoreCase(value))
	                    .orElseGet(() -> 
	                            Optional.ofNullable(span.tags().get("uri"))
	                                    .filter(value -> !"UNKNOWN".equalsIgnoreCase(value))
	                                    .orElse(null));
	       
	    if (method != null && uri != null) {
	        return getOperation(String.format("%s %s", method, uri));
	    }

	    return getOperation(span.name());
	}
	
	private String getOperation(String operation) {
		
		if (operation.contains("/api/chat")) {
			return "LLM Chat Request";
		}

		if (operation.contains("/api/embed")) {
			return "Embedding Request";
		}

	    return operation;
	}
	
	public boolean isRelevantSpan(ZipkinSpan span) {
	    return !IGNORED_SPANS.contains(span.name());
	}

}
