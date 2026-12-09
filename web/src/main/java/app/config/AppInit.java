package app.config;

import app.web.AppStatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"app"})
@EnableJpaRepositories(basePackages = {"app.persistence.repository"})
@EntityScan(basePackages = {"app.persistence.entity"})
public class AppInit extends SpringBootServletInitializer {

    private static final Logger log = LoggerFactory.getLogger(AppInit.class);

    @Override
    protected SpringApplicationBuilder configure(
            SpringApplicationBuilder application) {

        return application.sources(AppInit.class);
    }

    public static void main(String[] args) {

        ApplicationContext context =
                SpringApplication.run(AppInit.class, args);

        log.info("\n--------------------------------------------------");
        log.info("ПЕРЕВІРКА ЗАВАНТАЖЕННЯ ПАРАМЕТРІВ ТА БІНІВ:");

        AppStatsService statsService =
                context.getBean(AppStatsService.class);

        statsService.printCustomProperties();

        log.info("{}", statsService.getQuickStatsSummary());
        log.info("--------------------------------------------------\n");
        log.info("Started at http://localhost:8080/books");
    }
}