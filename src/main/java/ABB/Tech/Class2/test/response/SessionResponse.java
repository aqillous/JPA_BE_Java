package ABB.Tech.Class2.test.response;

import java.time.Instant;

public record SessionResponse(
        String sessionId,
        Instant loginAt,
        Instant expiresAt,
        boolean current) { }
