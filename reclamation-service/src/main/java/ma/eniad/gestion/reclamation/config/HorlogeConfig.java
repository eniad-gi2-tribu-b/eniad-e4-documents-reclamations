package ma.eniad.gestion.reclamation.config;

import java.time.Clock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//l'horloge est injecté pour fixer l'heure dans les tests
@Configuration
public class HorlogeConfig {

    @Bean
    @ConditionalOnMissingBean(Clock.class)
    public Clock horloge() {
        return Clock.systemUTC();
    }
}