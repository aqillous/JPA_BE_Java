package ABB.Tech.Class2.test.config;

import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.response.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI schoolOpenAPI() {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .info(new Info()
                        .title("School API")
                        .version("1.0.0")
                        .description("REST API for departments, employees, students, courses, authors, books, "
                                + "users and passports.\n\n"
                                + "Every error has the same shape (`ErrorResponse`) and a unique code. "
                                + "The message language is chosen with `?lang=` or the `Accept-Language` header "
                                + "(az, eng, rus). Every response carries an `X-Trace-Id` header."
                                + errorCodeTable()));
    }

    @Bean
    public OpenApiCustomizer globalCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            ModelConverters.getInstance().read(ErrorResponse.class)
                    .forEach(openApi.getComponents()::addSchemas);

            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(pathItem ->
                    pathItem.readOperations().forEach(this::customizeOperation));
        };
    }

    private void customizeOperation(Operation operation) {
        addHeader(operation, "Accept-Language",
                "Response language: az, eng or rus (default az). ?lang= overrides this header.",
                new StringSchema()._enum(List.of("az", "eng", "rus"))._default("az"));
        addHeader(operation, "X-Trace-Id",
                "Optional trace id (8-64 letters, digits or dashes). Generated if missing or invalid.",
                new StringSchema());

        if (operation.getResponses() == null) {
            operation.setResponses(new ApiResponses());
        }
        ApiResponses responses = operation.getResponses();
        addError(responses, "400", "Validation or malformed request (ERR-1000 ... ERR-1004)");
        // @SecurityRequirements with no value gives an empty list = public endpoint (register/login/refresh)
        boolean isPublic = operation.getSecurity() != null && operation.getSecurity().isEmpty();
        if (!isPublic) {
            addError(responses, "401", "Missing, expired, invalid or revoked token (ERR-2700 ... ERR-2706)");
            addError(responses, "403", "Role is not allowed or the account is disabled (ERR-2707, ERR-2708)");
        }
        addError(responses, "404", "Resource not found (ERR-2xxx or ERR-1006)");
        addError(responses, "409", "Conflict: already exists or business rule (ERR-2xxx or ERR-1007)");
        addError(responses, "500", "Unexpected server error (ERR-1001)");
    }

    private void addHeader(Operation operation, String name, String description, Schema<?> schema) {
        boolean exists = operation.getParameters() != null && operation.getParameters().stream()
                .anyMatch(p -> name.equalsIgnoreCase(p.getName()) && "header".equals(p.getIn()));
        if (exists) {
            return;
        }
        operation.addParametersItem(new HeaderParameter()
                .name(name)
                .description(description)
                .required(false)
                .schema(schema));
    }

    private void addError(ApiResponses responses, String status, String description) {
        if (responses.containsKey(status)) {
            return;
        }
        Schema<?> ref = new Schema<>().$ref("#/components/schemas/ErrorResponse");
        responses.addApiResponse(status, new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", new MediaType().schema(ref))));
    }

    private String errorCodeTable() {
        StringBuilder sb = new StringBuilder("\n\n### Error codes\n\n")
                .append("| Code | HTTP | Name | Message key |\n")
                .append("|---|---|---|---|\n");
        for (ErrorCode errorCode : ErrorCode.values()) {
            sb.append("| ").append(errorCode.getCode())
                    .append(" | ").append(errorCode.getStatus().value())
                    .append(" | ").append(errorCode.name())
                    .append(" | `").append(errorCode.getMessageKey()).append("` |\n");
        }
        return sb.toString();
    }
}