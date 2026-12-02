package mentoring.acomi.assistantservice.application.services.trace;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import mentoring.acomi.assistantservice.application.context.TraceAnalysisContext;
import mentoring.acomi.assistantservice.application.dto.TraceAnalysis;
import mentoring.acomi.assistantservice.application.prompt.PromptFormatter;

@Service
public class TraceAnalyzer {
	
	private final Resource prompt;
	private final ChatClient chatClient;
	private final PromptFormatter promptFormatter;

	public TraceAnalyzer(ChatClient.Builder builder, @Value("${trace.analysis.prompt}") Resource prompt, 
			PromptFormatter promptFormatter) {
		this.prompt = prompt;
		this.chatClient = builder.build();
		this.promptFormatter = promptFormatter;
	}
	
	public TraceAnalysis analyzeTraceContext(TraceAnalysisContext context) {

		return chatClient.prompt()
				.user(spec -> spec.text(prompt)
						.param("traceId", context.traceId())
						.param("duration", context.duration())
						.param("services", promptFormatter.formatServices(context.services()))
						.param("spans", promptFormatter.formatSpans(context.spans())))
				.options(OllamaChatOptions.builder().temperature(0.2).numPredict(500))
				.call()
				.entity(TraceAnalysis.class);
	}
}
