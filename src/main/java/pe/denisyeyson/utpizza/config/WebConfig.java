package pe.denisyeyson.utpizza.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RoleSessionInterceptor roleSessionInterceptor;

    public WebConfig(RoleSessionInterceptor roleSessionInterceptor) {
        this.roleSessionInterceptor = roleSessionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(roleSessionInterceptor);
    }
}
