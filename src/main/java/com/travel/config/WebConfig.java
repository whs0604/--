package com.travel.config;

import com.travel.filter.AuthInterceptor;
import com.travel.filter.CsrfInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AuthInterceptor authInterceptor;
    private final CsrfInterceptor csrfInterceptor;
    private final String uploadDir;

    public WebConfig(AuthInterceptor authInterceptor, CsrfInterceptor csrfInterceptor,
                     @Value("${app.upload-dir}") String uploadDir) {
        this.authInterceptor = authInterceptor;
        this.csrfInterceptor = csrfInterceptor;
        this.uploadDir = uploadDir;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(csrfInterceptor).addPathPatterns("/**");
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/profile/**", "/strategy/create", "/strategy/mine", "/strategy/delete",
                        "/comment/**", "/favorite/**", "/ai/**", "/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location=java.nio.file.Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        if(!location.endsWith("/"))location+="/";
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}
