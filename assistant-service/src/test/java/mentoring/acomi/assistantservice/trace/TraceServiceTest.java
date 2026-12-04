package mentoring.acomi.assistantservice.trace;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mentoring.acomi.assistantservice.application.context.TraceAnalysisContext;
import mentoring.acomi.assistantservice.application.dto.TraceAnalysis;
import mentoring.acomi.assistantservice.application.dto.TraceDetail;
import mentoring.acomi.assistantservice.application.services.trace.TraceAnalyzer;
import mentoring.acomi.assistantservice.application.services.trace.TraceService;
import mentoring.acomi.assistantservice.application.trace.TraceRepository;

@ExtendWith(MockitoExtension.class)
public class TraceServiceTest {

    private static final String TRACE_ID = "trace-1";

    @Mock
    private TraceRepository traceRepository;

    @Mock
    private TraceAnalyzer analyzer;

    @InjectMocks
    private TraceService service;

    @Test
    void shouldAnalyzeTrace() {

    	TraceDetail traceDetail = new TraceDetail(TRACE_ID, 34035, Set.of("api-gateway", "assistant-service"), 2, List.of());
        TraceAnalysisContext context = new TraceAnalysisContext(TRACE_ID, 34035, Set.of("api-gateway", "assistant-service"), List.of());

        TraceAnalysis expected = new TraceAnalysis("summary", List.of("finding 1"), List.of("recommendation 1"));

        when(traceRepository.findRelevantSpansByTraceId(TRACE_ID)).thenReturn(traceDetail);
        when(analyzer.analyzeTraceContext(context)).thenReturn(expected);

        TraceAnalysis result = service.analyzeTrace(TRACE_ID);

        assertNotNull(result);

        assertEquals("summary", result.summary());

        assertEquals(1, result.findings().size());

        assertEquals(1, result.recommendations().size());

        verify(traceRepository).findRelevantSpansByTraceId(TRACE_ID);
        verify(analyzer).analyzeTraceContext(context);
        
    }
}
