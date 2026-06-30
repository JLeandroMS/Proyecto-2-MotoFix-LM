package cr.ac.ucr.motofix.config;

import cr.ac.ucr.motofix.web.AdminInterceptor;
import cr.ac.ucr.motofix.web.AuthInterceptor;
import cr.ac.ucr.motofix.web.SalesInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AuthInterceptor authInterceptor;
    private final AdminInterceptor adminInterceptor;
    private final SalesInterceptor salesInterceptor;

    public WebConfig(AuthInterceptor authInterceptor, AdminInterceptor adminInterceptor,
                     SalesInterceptor salesInterceptor) {
        this.authInterceptor = authInterceptor;
        this.adminInterceptor = adminInterceptor;
        this.salesInterceptor = salesInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/css/**", "/js/**", "/images/**", "/error");

        registry.addInterceptor(adminInterceptor)
                .addPathPatterns(
                        "/users/**",
                        "/clients/new", "/clients/*/edit", "/clients/*/toggle",
                        "/motorcycles/new", "/motorcycles/*/edit", "/motorcycles/*/toggle",
                        "/services/new", "/services/*/edit", "/services/*/toggle",
                        "/parts/new", "/parts/*/edit", "/parts/*/toggle",
                        "/orders/new", "/orders/*/edit");

        registry.addInterceptor(salesInterceptor)
                .addPathPatterns("/sales/**", "/orders/*/pay", "/invoices/**");
    }
}
