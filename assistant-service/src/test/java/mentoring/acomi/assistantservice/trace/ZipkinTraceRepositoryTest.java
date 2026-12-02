package mentoring.acomi.assistantservice.trace;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import mentoring.acomi.assistantservice.infrastructure.trace.model.LocalEndpoint;
import mentoring.acomi.assistantservice.infrastructure.trace.model.ZipkinSpan;
import mentoring.acomi.assistantservice.infrastructure.trace.zipkin.ZipkinTraceRepository;

public class ZipkinTraceRepositoryTest {

   private final ZipkinTraceRepository service = new ZipkinTraceRepository(null, null);

    @Test
    void shouldSelectSlowestServerSpan() {

        Instant timestamp = Instant.now();

        ZipkinSpan authSpan = new ZipkinSpan("trace-1", "span-1", "api-gateway-span", null, "authenticate bearertoken", 5000L, 
        		                   new LocalEndpoint("book-service"), timestamp.toEpochMilli(), Map.of());

        ZipkinSpan slowestServerSpan = new ZipkinSpan("trace-1", "span-2", "api-gateway-span", "SERVER", "http get /books", 250000L, 
                					new LocalEndpoint("book-service"), timestamp.toEpochMilli(), Map.of());

        ZipkinSpan fasterServerSpan = new ZipkinSpan("trace-1", "span-3", "api-gateway-span", "SERVER", "http get /loans", 100000L,
                					new LocalEndpoint("loan-service"), timestamp.toEpochMilli(), Map.of());

        Optional<ZipkinSpan> representativeSpan = service.findRepresentativeSpan(List.of(authSpan, fasterServerSpan, slowestServerSpan));

        assertTrue(representativeSpan.isPresent());
        
        ZipkinSpan span = representativeSpan.get();
        
        assertEquals("trace-1", span.traceId());
        assertEquals("http get /books", span.name());
        assertEquals("book-service", span.localEndpoint().serviceName());
        assertEquals(250000L, span.duration());
        
    }
}