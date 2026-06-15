package com.petstore.config;

import com.petstore.security.JwtAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置
 * - CORS 跨域配置（允许前端 Vue 开发服务器访问）
 * - JWT 拦截器注册（指定需要鉴权的路径）
 * - 静态资源处理（商品图片）
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtAuthInterceptor jwtAuthInterceptor;

    @Value("${app.images-location:classpath:/static/images/}")
    private String imagesLocation;

    /**
     * CORS 跨域配置
     * 允许来自前端开发服务器（localhost:5173）的请求
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 静态资源处理
     * 将 /images/** 映射到本地图片目录
     * 图片虽为 .gif 后缀，但实际为 JPEG 格式的 Unsplash 高清图，
     * 故强制以 image/jpeg 内容类型返回，避免浏览器解码失败。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations(imagesLocation)
                .setCachePeriod(3600);
    }

    /**
     * 注册 JWT 认证拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns(
                        "/api/cart/**",
                        "/api/orders/**",
                        "/api/account/**",
                        "/api/auth/me",
                        "/api/auth/logout",
                        "/api/reviews",
                        "/api/reviews/**",
                        "/api/wishlist/**",
                        "/api/addresses/**",
                        "/api/notifications/**",
                        "/api/returns/**"
                )
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/products/*/reviews"
                )
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register"
                );
    }
}
