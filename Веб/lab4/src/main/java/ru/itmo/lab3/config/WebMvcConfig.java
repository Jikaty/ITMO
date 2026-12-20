package ru.itmo.lab3.config;


import jakarta.enterprise.inject.spi.CDI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import ru.itmo.lab3.controller.CompareController;
import ru.itmo.lab3.repository.ReportRepository;
import ru.itmo.lab3.service.AreaService;
import ru.itmo.lab3.service.CompareService;

@Configuration
@EnableWebMvc
public class WebMvcConfig {

    @Bean
    public AreaService areaService() {
        return CDI.current().select(AreaService.class).get();
    }

    @Bean
    public CompareService comparisonService(AreaService areaService) {
        return new CompareService(areaService);
    }

    @Bean
    public CompareController comparisonController(AreaService areaService, CompareService compareService) {
        ReportRepository reportRepository = CDI.current().select(ReportRepository.class).get();
        return new CompareController(areaService, reportRepository, compareService);
    }

    @Bean
    public SpringResourceTemplateResolver templateResolver() {
        var templateResolver = new SpringResourceTemplateResolver();
        templateResolver.setPrefix("/WEB-INF/lab4/");
        templateResolver.setSuffix(".html");
        templateResolver.setCharacterEncoding("UTF-8");
        return templateResolver;
    }

    @Bean
    public ThymeleafViewResolver viewResolver() {
        var templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(templateResolver());
        var viewResolver = new ThymeleafViewResolver();
        viewResolver.setTemplateEngine(templateEngine);
        viewResolver.setCharacterEncoding("UTF-8");
        return viewResolver;
    }

    @Bean
    public ReportRepository reportRepository() {
        return CDI.current().select(ReportRepository.class).get();
    }



}
