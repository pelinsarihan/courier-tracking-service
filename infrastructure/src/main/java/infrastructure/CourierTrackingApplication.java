package infrastructure;

import application.shared.annotation.ApplicationService;
import domain.shared.annotation.DomainService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@ComponentScan(
        basePackages = {"infrastructure", "application", "domain"},
        includeFilters = {@ComponentScan.Filter(type = FilterType.ANNOTATION, value = {DomainService.class,
                ApplicationService.class})})
public class CourierTrackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourierTrackingApplication.class, args);
    }
}
