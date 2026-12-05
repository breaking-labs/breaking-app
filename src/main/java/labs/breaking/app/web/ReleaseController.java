package labs.breaking.app.web;

import java.util.Map;
import labs.breaking.app.ReleaseInfo;
import labs.breaking.app.llm.LlmProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReleaseController {

    private final ReleaseInfo release;
    private final LlmProperties llm;

    public ReleaseController(ReleaseInfo release, LlmProperties llm) {
        this.release = release;
        this.llm = llm;
    }

    @GetMapping("/api/release")
    public Map<String, String> release() {
        return Map.of(
                "version", release.version(),
                "commit", release.commit(),
                "pullRequest", release.pullRequest(),
                "ticket", release.ticket(),
                "promptVersion", llm.promptVersion(),
                "model", llm.model());
    }
}
