package mentoring.acomi.assistantservice.infrastructure.trace.zipkin;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import mentoring.acomi.assistantservice.application.dto.TraceSummary;
import mentoring.acomi.assistantservice.application.model.SpanDetail;
import mentoring.acomi.assistantservice.application.model.TraceDetail;
import mentoring.acomi.assistantservice.application.trace.TraceRepository;
import mentoring.acomi.assistantservice.infrastructure.trace.model.ZipkinSpan;

@Component
public class ZipkinTraceRepository implements TraceRepository {

	private final ZipkinClient client;
	private final ZipkinTraceMapper mapper;

	public ZipkinTraceRepository(ZipkinClient client, ZipkinTraceMapper mapper) {
		this.client = client;
		this.mapper = mapper;
	}

	@Override
	public List<TraceSummary> findRecentTraces(int limit) {

		List<List<ZipkinSpan>> traces = client.getRecentTraces(limit);

		if (traces == null) {
			return List.of();
		}

		return traces.stream().map(this::findRepresentativeSpan).flatMap(Optional::stream).map(mapper::toSummary)
				.toList();
	}

	@Override
	public TraceDetail findByTraceId(String traceId) {
		 List<ZipkinSpan> spans = client.getTraceDetail(traceId);
		 return getTraceDetail(traceId, spans);
	}

	public Optional<ZipkinSpan> findRepresentativeSpan(List<ZipkinSpan> trace) {

		Optional<ZipkinSpan> applicationSpan = trace.stream().filter(span -> "SERVER".equals(span.kind()))
				.filter(span -> !"api-gateway".equals(getServiceName(span)))
				.max(Comparator.comparingLong(ZipkinSpan::duration));

		if (applicationSpan.isPresent()) {
			return applicationSpan;
		}

		return trace.stream().filter(span -> "SERVER".equals(span.kind())).max(Comparator.comparingLong(ZipkinSpan::duration));
	}

	private TraceDetail getTraceDetail(String traceId, List<ZipkinSpan> spans) {
		
		List<SpanDetail> spansDetail = spans.stream().filter(mapper::isRelevantSpan)
				                                     .sorted(Comparator.comparingLong(ZipkinSpan::duration).reversed())
				                                     .map(mapper::toDetail)
				                                     .toList();
		
		 long duration = spansDetail.stream().mapToLong(SpanDetail::duration).max().orElse(0);
		 
		 Set<String> services = spansDetail.stream().map(SpanDetail::service).collect(Collectors.toCollection(LinkedHashSet::new));
		 
		 return new TraceDetail(traceId, duration, services, services.size(), spansDetail);
	}
	
	private String getServiceName(ZipkinSpan span) {
		return span.localEndpoint() != null ? span.localEndpoint().serviceName() : "unknown";
	}
}
