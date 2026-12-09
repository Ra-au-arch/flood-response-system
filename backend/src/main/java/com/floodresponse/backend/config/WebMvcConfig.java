package com.floodresponse.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:uploads/images}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Uploads serving
        File uploadFolder = new File(uploadDir);
        String uploadAbsolutePath = uploadFolder.getAbsolutePath().replace("\\", "/");
        if (!uploadAbsolutePath.endsWith("/")) {
            uploadAbsolutePath += "/";
        }

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadAbsolutePath);

        // Admin Dashboard Static Web App serving
        String projectRoot = Paths.get("").toAbsolutePath().getParent().toString().replace("\\", "/");
        String adminDashboardPath = projectRoot + "/admin-dashboard/";

        registry.addResourceHandler("/dashboard/**")
                .addResourceLocations("file:" + adminDashboardPath, "file:../admin-dashboard/", "classpath:/static/dashboard/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/dashboard", "/dashboard/index.html");
    }
}
