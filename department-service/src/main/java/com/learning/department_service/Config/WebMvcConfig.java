// This class registers RequestInterceptor with DispatcherServlet.

package com.learning.department_service.Config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration  // creates an object of this class and stores it in Spring IOC Container.
@RequiredArgsConstructor    // creates constructor for all final fields.
public class WebMvcConfig implements WebMvcConfigurer  // WebMvcConfigurer is interface provided by Spring MVC.
{
    private final RequestInterceptor requestInterceptor;

    // Register your interceptor with DispatcherServlet
    // addPathPatterns = which URLs this interceptor applies to
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestInterceptor)
                .addPathPatterns("/api/**");  // applies to all /api/* endpoints
    }

}
