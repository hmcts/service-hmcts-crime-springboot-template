package uk.gov.hmcts.cp.integration;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uk.gov.hmcts.cp.filters.CorrelationId.HEADER;
import static uk.gov.hmcts.cp.filters.CorrelationId.isValid;
import static uk.gov.hmcts.cp.integration.TracingTestEndpoints.PING;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TracingTestEndpoints.class)
class TracingIntegrationTest {

    private static final String UUID_CORRELATION_ID = "12345678-1234-1234-1234-123456789012";
    private static final String VALID_NON_UUID_ID = "abc.123_XYZ-7.abc.123_XYZ-7.abc1";
    private static final String TOO_SHORT_ID = "abc.123_XYZ-7.abc.123_XYZ-7.abc";

    @Resource
    private MockMvc mockMvc;

    @Test
    void request_with_correlation_id_header_should_echo_it_in_response() throws Exception {
        assertThat(correlationIdReturnedFor(UUID_CORRELATION_ID)).isEqualTo(UUID_CORRELATION_ID);
    }

    @Test
    void request_with_a_correlation_id_that_is_not_a_uuid_should_be_accepted_unchanged() throws Exception {
        assertThat(correlationIdReturnedFor(VALID_NON_UUID_ID)).isEqualTo(VALID_NON_UUID_ID);
    }

    @Test
    void request_without_correlation_id_header_should_generate_one_in_response() throws Exception {
        assertThat(isValid(correlationIdReturnedFor(null))).isTrue();
    }

    @Test
    void request_with_blank_correlation_id_header_should_get_a_generated_one() throws Exception {
        assertGeneratedInsteadOf(" ".repeat(40));
    }

    @Test
    void request_with_a_too_short_correlation_id_header_should_get_a_generated_one() throws Exception {
        assertGeneratedInsteadOf(TOO_SHORT_ID);
    }

    @Test
    void request_with_an_over_long_correlation_id_header_should_get_a_generated_one() throws Exception {
        assertGeneratedInsteadOf("a".repeat(65));
    }

    @Test
    void request_with_illegal_characters_in_the_correlation_id_header_should_get_a_generated_one() throws Exception {
        assertGeneratedInsteadOf("not valid!.abc.123_XYZ-7.abc.123");
    }

    @Test
    void bad_request_response_should_carry_the_correlation_id() throws Exception {
        final MvcResult result = mockMvc.perform(get(PING + "/not-a-number").header(HEADER, UUID_CORRELATION_ID))
                .andExpect(status().isBadRequest())
                .andReturn();

        assertThat(result.getResponse().getHeader(HEADER)).isEqualTo(UUID_CORRELATION_ID);
    }

    @Test
    void not_found_response_should_carry_the_correlation_id() throws Exception {
        final MvcResult result = mockMvc.perform(get("/test/no-such-endpoint").header(HEADER, UUID_CORRELATION_ID))
                .andExpect(status().isNotFound())
                .andReturn();

        assertThat(result.getResponse().getHeader(HEADER)).isEqualTo(UUID_CORRELATION_ID);
    }

    @Test
    void actuator_request_should_not_be_given_a_correlation_id() throws Exception {
        final MvcResult result = mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getHeader(HEADER)).isNull();
    }

    private void assertGeneratedInsteadOf(final String inboundHeader) throws Exception {
        final String returned = correlationIdReturnedFor(inboundHeader);

        assertThat(returned).isNotEqualTo(inboundHeader);
        assertThat(isValid(returned)).isTrue();
    }

    private String correlationIdReturnedFor(final String inboundHeader) throws Exception {
        final var request = get(PING);
        if (inboundHeader != null) {
            request.header(HEADER, inboundHeader);
        }
        final MvcResult result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andReturn();
        return result.getResponse().getHeader(HEADER);
    }
}
