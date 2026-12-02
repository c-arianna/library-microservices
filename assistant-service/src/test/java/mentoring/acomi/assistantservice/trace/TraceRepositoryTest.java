package mentoring.acomi.assistantservice.trace;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.model.SpanDetail;
import mentoring.acomi.assistantservice.application.model.TraceDetail;
import mentoring.acomi.assistantservice.application.trace.TraceRepository;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@SpringBootTest
@ActiveProfiles("test")
public class TraceRepositoryTest {

	private static final String TRACE_ID = "trace-1";
	private static final String TRACE_DETAIL_URL = String.format("/api/v2/trace/%s", TRACE_ID);
    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).build();
    
    @Autowired
    private TraceRepository repository;

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("zipkin.query.url", wireMock::baseUrl);
    }

    @BeforeEach
    void setup() {

        wireMock.stubFor(get(urlPathEqualTo("/api/v2/traces")).withQueryParam("limit", equalTo("10"))
        		        .willReturn(ok().withHeader("Content-Type", "application/json")
                                        .withBody("""
                                                [
                                                  [
                                                    {
                                                      "traceId":"trace-1",
                                                      "kind":"SERVER",
                                                      "name":"http get /books",
                                                      "duration":250000,
                                                      "timestamp": 1795805850519616,
                                                      "localEndpoint":{
                                                        "serviceName":"book-service"
                                                      }
                                                    }
                                                  ]
                                                ]
                                                """)
                        )
        );
        
        wireMock.stubFor(get(urlPathEqualTo(TRACE_DETAIL_URL))
		        .willReturn(ok().withHeader("Content-Type", "application/json")
                                .withBody("""
                                        [
                                            {
                                              "traceId":"trace-1",
                                              "kind":"SERVER",
                                              "name":"http get /loans",
                                              "duration":100000,
                                              "timestamp": 1795805850519616,
                                              "localEndpoint":{
                                                "serviceName":"loan-service"
                                              }
                                            }
                                        ]
                                        """)
                )
);
    }

    @Test
    void shouldLoadRecentTraces() {

        List<TraceSummary> traces = repository.findRecentTraces(10);

        assertEquals(1, traces.size());
        assertEquals("book-service", traces.get(0).service());
        assertEquals("http get /books", traces.get(0).operation());
        assertEquals(250, traces.get(0).duration());

    }
    
    @Test
    void shouldRetrieveTraceDetail() {

        TraceDetail traceDetail = repository.findByTraceId(TRACE_ID);

        wireMock.verify(getRequestedFor(urlPathEqualTo(TRACE_DETAIL_URL)));
        
        assertEquals(TRACE_ID, traceDetail.traceId());
        assertEquals(Set.of("loan-service"), traceDetail.services());
        assertEquals(100, traceDetail.duration());
        assertEquals(1, traceDetail.serviceCount());
        assertEquals(1, traceDetail.spans().size());
        
        SpanDetail span = traceDetail.spans().stream().findFirst().orElseThrow();
        
        assertEquals("http get /loans", span.operation());
        assertEquals(100, span.duration());
        assertEquals("loan-service", span.service());
        assertEquals("SERVER", span.kind());
        assertEquals(Instant.ofEpochMilli(1795805850519616L / 1000), span.timestamp());

    }
}