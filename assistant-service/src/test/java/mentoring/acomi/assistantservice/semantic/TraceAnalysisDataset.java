package mentoring.acomi.assistantservice.semantic;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import mentoring.acomi.assistantservice.application.context.TraceAnalysisContext;
import mentoring.acomi.assistantservice.application.model.SpanDetail;

public final class TraceAnalysisDataset {

    private TraceAnalysisDataset() {
    }

    public static TraceAnalysisContext llmBottleneckTrace() {

    	Instant timestamp = Instant.now();
    	
        return new TraceAnalysisContext(
                "trace-1",
                34035,
                Set.of(
                        "api-gateway",
                        "assistant-service"
                ),
                List.of(
                        new SpanDetail(
                        		"gateway-span",
                        		null,
                                "GET /assistant/books/1942788762/similar",
                                "api-gateway",
                                "SERVER",
                                34035,
                                timestamp
                        ),
                        new SpanDetail(
                        		"books-span",
                        		"gateway-span",
                                "GET /books/1942788762/similar",
                                "assistant-service",
                                "SERVER",
                                33888,
                                timestamp
                        ),
                        new SpanDetail(
                        		"llm-span",
                        		"books-span",
                                "LLM Chat Request",
                                "assistant-service",
                                "CLIENT",
                                33012,
                                timestamp
                        ),
                        new SpanDetail(
                        		"embedding-span",
                        		"llm-span",
                                "Embedding Request",
                                "assistant-service",
                                "CLIENT",
                                68,
                                timestamp
                        )
                )
        );
    }
    
    public static TraceAnalysisContext slowServiceTrace() {

        Instant timestamp = Instant.now();

        return new TraceAnalysisContext(
                "trace-2",
                15500,
                Set.of(
                        "api-gateway",
                        "assistant-service",
                        "book-service"
                ),
                List.of(
                        new SpanDetail(
                                "gateway-span",
                                null,
                                "GET /assistant/search",
                                "api-gateway",
                                "SERVER",
                                15500,
                                timestamp
                        ),

                        new SpanDetail(
                                "assistant-span",
                                "gateway-span",
                                "GET /search",
                                "assistant-service",
                                "SERVER",
                                15400,
                                timestamp
                        ),

                        new SpanDetail(
                                "catalog-client-span",
                                "assistant-span",
                                "Catalog Search Request",
                                "assistant-service",
                                "CLIENT",
                                14800,
                                timestamp
                        ),

                        new SpanDetail(
                                "catalog-server-span",
                                "catalog-client-span",
                                "POST /catalog/search",
                                "catalog-service",
                                "SERVER",
                                14750,
                                timestamp
                        ),

                        new SpanDetail(
                                "db-span",
                                "catalog-server-span",
                                "Database Query",
                                "catalog-service",
                                "CLIENT",
                                14500,
                                timestamp
                        )
                )
        );
    }

}