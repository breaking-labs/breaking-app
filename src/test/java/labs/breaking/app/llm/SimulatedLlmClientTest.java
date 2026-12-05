package labs.breaking.app.llm;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SimulatedLlmClientTest {

    @Test
    void otherModelsAreSlowerThanTheBaseline() {
        assertThat(new SimulatedLlmClient("gpt-4.1").maxLatencyMillis())
                .isGreaterThan(new SimulatedLlmClient(SimulatedLlmClient.BASELINE_MODEL).maxLatencyMillis() * 5);
    }

    @Test
    void answersInJsonOnlyWhenThePromptAsksForIt() {
        SimulatedLlmClient client = new SimulatedLlmClient(SimulatedLlmClient.BASELINE_MODEL);
        assertThat(client.complete("Respond only with a JSON object", "hi")).startsWith("{");
        assertThat(client.complete("Be friendly", "hi")).doesNotStartWith("{");
    }
}
