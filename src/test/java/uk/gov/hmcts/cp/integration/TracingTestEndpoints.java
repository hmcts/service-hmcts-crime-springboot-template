package uk.gov.hmcts.cp.integration;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import static uk.gov.hmcts.cp.filters.CorrelationId.HEADER;
import static uk.gov.hmcts.cp.filters.CorrelationId.isValid;

@TestConfiguration
@RestController
public class TracingTestEndpoints {

    public static final String PING = "/test/ping";
    public static final String ECHO = "/test/echo";
    public static final String INVALID = "invalid";
    public static final String VALID = "valid";

    @GetMapping(PING)
    public String ping() {
        return "pong";
    }

    @GetMapping(PING + "/{count}")
    public String ping(@PathVariable final int count) {
        return "pong".repeat(count);
    }

    @GetMapping(ECHO)
    public String echoCorrelationId(final HttpServletRequest request) {
        final String received = request.getHeader(HEADER);
        return isValid(received) ? VALID : INVALID;
    }
}
