package mentoring.acomi.assistantservice.trace;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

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
import mentoring.acomi.assistantservice.application.trace.TraceRepository;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@SpringBootTest
@ActiveProfiles("test")
public class TraceRepositoryTest {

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
    }

    @Test
    void shouldLoadRecentTraces() {

        List<TraceSummary> traces = repository.findRecentTraces(10);

        assertEquals(1, traces.size());
        assertEquals("book-service", traces.get(0).service());
        assertEquals("http get /books", traces.get(0).operation());
        assertEquals(250, traces.get(0).duration());

    }
}