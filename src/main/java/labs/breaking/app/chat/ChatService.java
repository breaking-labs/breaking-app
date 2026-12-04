package labs.breaking.app.chat;

import io.opentelemetry.api.trace.Span;
import labs.breaking.app.ReleaseInfo;
import labs.breaking.app.context.CustomerContext;
import labs.breaking.app.context.CustomerContextCache;
import labs.breaking.app.llm.LlmClient;
import labs.breaking.app.llm.LlmProperties;
import labs.breaking.app.llm.PromptCatalog;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final CustomerContextCache contextCache;
    private final PromptCatalog prompts;
    private final LlmClient llm;
    private final LlmProperties llmProperties;
    private final AnswerParser parser;
    private final ReleaseInfo release;

    public ChatService(CustomerContextCache contextCache, PromptCatalog prompts, LlmClient llm,
            LlmProperties llmProperties, AnswerParser parser, ReleaseInfo release) {
        this.contextCache = contextCache;
        this.prompts = prompts;
        this.llm = llm;
        this.llmProperties = llmProperties;
        this.parser = parser;
        this.release = release;
    }

    public ChatResponse chat(ChatRequest request) {
        String promptVersion = llmProperties.promptVersion();
        Span span = Span.current();
        span.setAttribute("gen_ai.system", llm.system());
        span.setAttribute("gen_ai.request.model", llmProperties.model());
        span.setAttribute("app.prompt.version", promptVersion);
        span.setAttribute("app.customer.id", request.customerId());

        CustomerContext context = contextCache.get(request.customerId());
        String systemPrompt = prompts.render(promptVersion, context);
        String raw = llm.complete(systemPrompt, request.message());
        AgentAnswer answer = parser.parse(raw);

        span.setAttribute("app.answer.confidence", answer.confidence());
        return new ChatResponse(answer.answer(), answer.confidence(), promptVersion, llmProperties.model(),
                release.version());
    }
}
