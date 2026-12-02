package mentoring.acomi.assistantservice.infrastructure.trace.zipkin;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import mentoring.acomi.assistantservice.application.errors.TraceIntegrationException;
import mentoring.acomi.assistantservice.application.errors.TraceNotFoundException;
import mentoring.acomi.assistantservice.application.errors.TraceSystemUnavailableException;
import mentoring.acomi.assistantservice.infrastructure.trace.model.ZipkinSpan;

@Component
public class ZipkinClient {

	private final Logger logger = LogManager.getLogger(ZipkinClient.class);

	private final RestClient restClient;

	public ZipkinClient(RestClient.Builder builder, @Value("${zipkin.query.url}") String baseUrl) {
		logger.info("Zipkin URL: {}", baseUrl);
		this.restClient = builder.baseUrl(baseUrl).build();
	}

	public List<List<ZipkinSpan>> getRecentTraces(int limit) {
		try {

			List<List<ZipkinSpan>> traces = restClient.get()
					.uri(uriBuilder -> uriBuilder.path("/api/v2/traces").queryParam("limit", limit).build()).retrieve()
					.body(new ParameterizedTypeReference<List<List<ZipkinSpan>>>() {
					});

			if (traces == null) {
				throw new TraceIntegrationException("Zipkin returned an empty response");
			}
			
			return traces;

		} catch (ResourceAccessException ex) {
			throw new TraceSystemUnavailableException("Unable to contact Zipkin", ex);
		} catch (RestClientResponseException ex) {
			throw new TraceIntegrationException(String.format("Zipkin returned HTTP %s: %s", ex.getStatusCode(), ex.getResponseBodyAsString()), ex);
		} catch (RestClientException ex) {
			throw new TraceIntegrationException("Unexpected error calling Zipkin", ex);
		}

	}
	
	public List<ZipkinSpan> getTraceDetail(String traceId) {
		
		try {

			List<ZipkinSpan> spans = restClient.get().uri("/api/v2/trace/{traceId}", traceId)
					                                 .retrieve()
					                                 .body(new ParameterizedTypeReference<List<ZipkinSpan>>() {});

			if (spans == null) {
				throw new TraceIntegrationException("Zipkin returned an empty response");
			}
			
			return spans;

		} catch (HttpClientErrorException.NotFound ex) {
	        throw new TraceNotFoundException(String.format("Trace ID: %s not found", traceId), ex);
	    }catch (ResourceAccessException ex) {
			throw new TraceSystemUnavailableException("Unable to contact Zipkin", ex);
		} catch (RestClientResponseException ex) {
			throw new TraceIntegrationException(String.format("Zipkin returned HTTP %s: %s", ex.getStatusCode(), ex.getResponseBodyAsString()), ex);
		} catch (RestClientException ex) {
			throw new TraceIntegrationException("Unexpected error calling Zipkin", ex);
		}

	}

}
