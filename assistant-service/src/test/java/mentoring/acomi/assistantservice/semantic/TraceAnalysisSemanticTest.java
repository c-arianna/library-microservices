package mentoring.acomi.assistantservice.semantic;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import mentoring.acomi.assistantservice.application.context.TraceAnalysisContext;
import mentoring.acomi.assistantservice.application.dto.TraceAnalysis;
import mentoring.acomi.assistantservice.application.services.trace.TraceAnalyzer;

@SpringBootTest
@Tag("semantic")
@ActiveProfiles(profiles = {"semantic", "test"})
public class TraceAnalysisSemanticTest {

	@Autowired
	private TraceAnalyzer analyzer;

	@ParameterizedTest
	@MethodSource("tracesDataset")
	void shouldIdentifyExpectedBottleneck(TraceAnalysisContext context, Set<String> expectedKeywords) {

		TraceAnalysis analysis = analyzer.analyzeTraceContext(context);
		
		String content = String.format("%s %s %s", analysis.summary(), String.join(" ", analysis.findings()),
				String.join(" ", analysis.recommendations())).toLowerCase();
		
		assertFalse(analysis.summary().isBlank());
		assertFalse(analysis.findings().isEmpty());
		assertFalse(analysis.recommendations().isEmpty());
		
		assertTrue(expectedKeywords.stream().map(String::toLowerCase).anyMatch(content::contains));
		
	}

	static Stream<Arguments> tracesDataset() {
		return Stream.of(Arguments.of(TraceAnalysisDataset.llmBottleneckTrace(), Set.of("llm", "chat")),
				 		 Arguments.of(TraceAnalysisDataset.slowServiceTrace(), Set.of("database", "catalog"))
				 );
	}
}
