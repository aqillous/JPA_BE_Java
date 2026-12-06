package ABB.Tech.Class2.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

@Configuration
public class LocalConfig {

    @Bean
    public LocaleResolver localeResolver() {
        return new LanguageLocalResolver();
    }

}
