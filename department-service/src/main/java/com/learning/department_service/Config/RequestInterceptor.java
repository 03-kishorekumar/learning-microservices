// Whenever request comes to application, request first goes through DispatcherServlet,
// then through Interceptor and finally reaches Controller.

package com.learning.department_service.Config;

import jakarta.servlet.http.HttpServletRequest; // object contains everything about incoming request like URL, method, headers, etc.
import jakarta.servlet.http.HttpServletResponse; // object contains everything about outgoing response like status, headers, etc.
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;  // Interceptor is like security guard standing in front of controller.
import org.springframework.web.servlet.ModelAndView;    // this value is usually null.


@Slf4j      // Provides logging functionality
@Component  // Create an object of this class automatically and Store it inside Spring IOC Container.
public class RequestInterceptor implements HandlerInterceptor
{

    // Runs BEFORE controller method executes
    // DispatcherServlet calls this first
    @Override   // (preHandle) This method already exists inside HandlerInterceptor.
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
    {
        log.info("=== DISPATCHER SERVLET - preHandle ===");
        log.info("Request URL  : {}", request.getRequestURL());
        log.info("HTTP Method  : {}", request.getMethod());
        log.info("Handler      : {}", handler);
        return true; // return true = continue to controller
        // return false = block the request here
    }

    // Runs AFTER controller method executes
    // but BEFORE response is sent to client
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler,ModelAndView modelAndView)
    {
        log.info("=== DISPATCHER SERVLET - postHandle ===");
        log.info("Response Status: {}", response.getStatus());
    }

    // Runs AFTER response is sent to client
    // Good for cleanup / logging
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler,Exception ex)
    {
        log.info("=== DISPATCHER SERVLET - afterCompletion ===");
        log.info("Request completed for: {}", request.getRequestURI());
        if (ex != null) {
            log.error("Exception occurred: {}", ex.getMessage());
        }
    }
}
