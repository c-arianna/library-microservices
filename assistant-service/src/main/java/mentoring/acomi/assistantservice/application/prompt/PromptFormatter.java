package mentoring.acomi.assistantservice.application.prompt;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import mentoring.acomi.assistantservice.application.model.ReadingPathStep;
import mentoring.acomi.assistantservice.application.model.RelatedReadBook;
import mentoring.acomi.assistantservice.application.model.SpanDetail;
import mentoring.acomi.assistantservice.application.view.BookView;

@Component
public class PromptFormatter {

	public String formatBook(BookView book) {
		return """
				ISBN: %s
				Titolo: %s
				Autore: %s
				Descrizione: %s
				""".formatted(book.isbn(), book.title(), book.author(), book.description());
	}

	public String formatPath(List<ReadingPathStep> path) {
		return path.stream().map(step -> formatStep(step)).collect(Collectors.joining("\n\n"));
	}

	public String formatBooks(Map<Integer, BookView> books) {
		return books.entrySet().stream().map(entry -> formatBook(entry.getKey(), entry.getValue()))
				.collect(Collectors.joining("\n\n"));
	}

	public String formatServices(Set<String> services) {

		return services.stream().sorted().collect(Collectors.joining("\n- ", "- ", ""));
	}

	public String formatSpans(List<SpanDetail> spans) {

		if (spans == null || spans.isEmpty()) {
			return "Nessuno span disponibile.";
		}

		Map<String, List<SpanDetail>> children = spans.stream().filter(Objects::nonNull).filter(span -> span.parentSpanId() != null)
				.collect(Collectors.groupingBy(SpanDetail::parentSpanId));

		Set<String> spanIds = spans.stream().map(SpanDetail::spanId).filter(Objects::nonNull).collect(Collectors.toSet());
		
		List<SpanDetail> roots = spans.stream().filter(span -> span.parentSpanId() == null || !spanIds.contains(span.parentSpanId()))
		                .sorted(durationDesc()).toList();
		
		return roots.stream().map(root -> formatSpan(root, children, 0)).collect(Collectors.joining("\n"));
	
	}

	private String formatSpan(SpanDetail span, Map<String, List<SpanDetail>> children, int level) {

		String current = """
		            %s- %s [%s] (%s) %d ms
		            """.formatted(
		            indent(level),
		            defaultValue(span.operation(), "Operazione sconosciuta"),
		            defaultValue(span.service(), "Servizio sconosciuto"),
		            defaultValue(span.kind(), "INTERNAL"),
		            span.duration()
		    );

		String childContent = children.getOrDefault(span.spanId(), List.of()).stream() .filter(Objects::nonNull).sorted(durationDesc())
				.map(child -> formatSpan(child, children, level + 1)).collect(Collectors.joining());

		return String.format("%s%s", current, childContent);
	}

	private String indent(int level) {
		return "  ".repeat(Math.max(0, level));
	}

	private Comparator<SpanDetail> durationDesc() {
		return Comparator.comparingLong(SpanDetail::duration).reversed();
	}

	private String defaultValue(String value, String defaultValue) {
	    return value == null || value.isBlank() ? defaultValue : value;
	}
	
	private String formatStep(ReadingPathStep step) {
		return """
				Titolo: %s
				Autore: %s
				Descrizione: %s
				""".formatted(step.title(), step.author(), step.description());

	}

	public String formatRelatedBooks(List<RelatedReadBook> relatedReadBooks) {
		return relatedReadBooks.stream().map(book -> formatRelatedBook(book)).collect(Collectors.joining("\n\n"));
	}

	private String formatRelatedBook(RelatedReadBook relatedBook) {
		BookView book = relatedBook.book();
		return """
				Titolo: %s
				Autore: %s
				Descrizione: %s
				Score similiarità %f""".formatted(book.title(), book.author(), book.description(), relatedBook.score());
	}

	private String formatBook(int id, BookView book) {
		return """
				id: %d,
				Titolo: %s
				Autore: %s
				Descrizione: %s
				""".formatted(id, book.title(), book.author(), book.description());

	}
}