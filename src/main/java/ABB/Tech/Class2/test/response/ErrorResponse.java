package ABB.Tech.Class2.test.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Error body returned for every failed request")
public record ErrorResponse(

        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "Unique error code, independent of the language", example = "ERR-2000")
        String code,

        @Schema(description = "Message in the selected language", example = "Student not found: 99999")
        String message,

        @Schema(description = "Field -> message map. Filled only for validation errors",
                example = "{\"name\": \"This field is required\"}")
        Map<String, String> errors,

        @Schema(description = "Same value as the X-Trace-Id response header", example = "3f2a9c1e-7b4d-4c21-9a55-0d1f3e6b8a12")
        String traceId,

        @Schema(description = "When the error happened", example = "2026-11-03T09:58:08.290767")
        LocalDateTime timestamp
) {
}