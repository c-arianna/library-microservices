package mentoring.acomi.assistantservice.trace;

import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

import mentoring.acomi.assistantservice.infrastructure.trace.model.LocalEndpoint;
import mentoring.acomi.assistantservice.infrastructure.trace.model.ZipkinSpan;
import mentoring.acomi.assistantservice.infrastructure.trace.zipkin.ZipkinTraceMapper;

public class ZipkinTraceMapperTest {

	ZipkinTraceMapper mapper = new ZipkinTraceMapper();
	
	@Test
	void shouldIgnoreSecurityInfrastructureSpans() {

	    ZipkinSpan span = new ZipkinSpan("trace-1", "span-1", "api-gateway-span", null, "secured request", 100L, new LocalEndpoint("api-gateway"), 
	    		1795805850519616L, Map.of());

	    assertFalse(mapper.isRelevantSpan(span));
	}
	
	@Test
	void shouldUseHttpUrlWhenAvailable() {

	    ZipkinSpan span = new ZipkinSpan("trace-1", "span-1", null, "SERVER", "api-gateway", 100L, new LocalEndpoint("api-gateway"), 
	    		1795805850519616L, Map.of("method", "GET", "http.url", "/assistant/books/9788828781653/readingpath"));

	    assertEquals("GET /assistant/books/9788828781653/readingpath", mapper.toDetail(span).operation());
	    
	}
}
