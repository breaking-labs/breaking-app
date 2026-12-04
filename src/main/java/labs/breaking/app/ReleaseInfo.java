package labs.breaking.app;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Identifies the running release. Populated by CI so telemetry and deployment events share the same IDs. */
@ConfigurationProperties(prefix = "app.release")
public record ReleaseInfo(String version, String commit, String pullRequest, String ticket) {

    public ReleaseInfo {
        version = version == null || version.isBlank() ? "local" : version;
        commit = commit == null ? "" : commit;
        pullRequest = pullRequest == null ? "" : pullRequest;
        ticket = ticket == null ? "" : ticket;
    }
}
