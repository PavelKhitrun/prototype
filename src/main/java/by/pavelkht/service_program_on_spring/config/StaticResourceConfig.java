package by.pavelkht.service_program_on_spring.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Настраивает отдачу статических файлов (картинок) из локальной файловой системы по HTTP-запросам
 **/

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${app.image.details.bucket}")
    private String bucketDetails;

    @Value("${app.image.equipment.bucket}")
    private String bucketEquipment;



    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Всё что приходит на /images/details** — ищем в папке bucket
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:///" + bucketDetails + "/");

        // Все что приходит на /images/equipment/
        registry.addResourceHandler("/images/equipment/**")
                .addResourceLocations("file:///" + bucketEquipment + "/");
    }
}
