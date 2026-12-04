package labs.breaking.app.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class AnswerParserTest {

    private final AnswerParser parser = new AnswerParser(JsonMapper.builder().build());

    @Test
    void parsesJsonAnswer() {
        AgentAnswer answer = parser.parse("{\"answer\": \"On its way\", \"confidence\": 0.9}");

        assertThat(answer.answer()).isEqualTo("On its way");
        assertThat(answer.confidence()).isEqualTo(0.9);
    }

    @Test
    void acceptsCodeFencedJson() {
        AgentAnswer answer = parser.parse("```json\n{\"answer\": \"Hi\", \"confidence\": 0.5}\n```");

        assertThat(answer.answer()).isEqualTo("Hi");
    }

    @Test
    void rejectsProse() {
        assertThatThrownBy(() -> parser.parse("Sure! Your order is on its way."))
                .isInstanceOf(InvalidModelOutputException.class);
    }

    @Test
    void rejectsJsonWithoutAnswer() {
        assertThatThrownBy(() -> parser.parse("{\"reply\": \"Hi\"}"))
                .isInstanceOf(InvalidModelOutputException.class);
    }
}
