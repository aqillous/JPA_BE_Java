package ABB.Tech.Class2.test.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Locale;

public class LanguageLocalResolver extends AcceptHeaderLocaleResolver {

    private static final Locale AZ = Locale.forLanguageTag("az");
    private static final Locale EN = Locale.ENGLISH;
    private static final Locale RU = Locale.forLanguageTag("ru");

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        Locale fromParam = toLocale(request.getParameter("lang"));
        if (fromParam != null) {
            return fromParam;
        }
        Locale fromHeader = toLocale(request.getHeader("Accept-Language"));
        if (fromHeader != null) {
            return fromHeader;
        }
        return AZ;
    }

    private Locale toLocale(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String lang = raw.trim().toLowerCase(Locale.ROOT).split("[,;_-]")[0].trim();
        return switch (lang) {
            case "az" , "aze" -> AZ;
            case "en" , "eng" -> EN;
            case "ru" , "rus" -> RU;
            default -> null;
        };
    }

}