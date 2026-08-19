package cn.edu.nuc.config.security;

import cn.edu.nuc.config.security.detailservice.CustomerUserDetailService;
import cn.edu.nuc.config.security.filter.CheckTokenFilter;
import cn.edu.nuc.config.security.handler.CustomAccessDeineHandler;
import cn.edu.nuc.config.security.handler.LoginFailureHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * @Configuration: 表明SpringSecurityConfig类是一个配置类
 * @EnableWebSecurity：启动springsecurity
 * @EnableMethodSecurity(prePostEnabled = true)：启用方法级权限校验（@PreAuthorize 生效）
 * token 校验保留——所有请求必须携带有效 token，白名单除外。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SpringSecurityConfig {
    @Autowired
    private CustomerUserDetailService customerUserDetailService;
    @Autowired
    private LoginFailureHandler loginFailureHandler;
    @Autowired
    private CustomAccessDeineHandler customAccessDeineHandler;
    @Autowired
    private CheckTokenFilter checkTokenFilter;


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //解决跨域
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .headers((headers) -> headers.frameOptions((HeadersConfigurer.FrameOptionsConfig::disable)))
                //无状态
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 鉴权白名单, 配置绕过鉴权的接口
                .authorizeHttpRequests((authorized ) ->authorized
                        // 这里过滤一些 不需要token的接口地址
                        .requestMatchers("/api/sysUser/getImage", "/api/sysUser/login",
                                "/api/upload/uploadImage", "/images/**",
                                "/alipay/pay", "/alipay/notify").permitAll()
                        // 其余所有请求都必须登录（token 校验通过后自动写入登录态）
                        .anyRequest().authenticated()
                )
                //指定 登录鉴权时 查询用户信息的实现类
                .userDetailsService(customerUserDetailService)
                //token校验过滤器，放在UsernamePasswordAuthenticationFilter之前，解析token写入SecurityContext
                .addFilterBefore(checkTokenFilter, UsernamePasswordAuthenticationFilter.class)
                // 自定义异常处理
                .exceptionHandling((exceptionHandling) -> exceptionHandling
                        .authenticationEntryPoint(loginFailureHandler) // 匿名处理
                        .accessDeniedHandler(customAccessDeineHandler)  // 无权限处理
                );
        // 构建过滤链并返回
        return http.build();
    }

    /**
     * 禁用Spring Boot对Filter类型bean的自动Servlet注册,
     * 否则CheckTokenFilter会被自动注册成Servlet过滤器(对所有请求生效),
     * 与SecurityFilterChain中的addFilterBefore重复执行
     */
    @Bean
    public FilterRegistrationBean<CheckTokenFilter> checkTokenFilterRegistration(CheckTokenFilter checkTokenFilter) {
        FilterRegistrationBean<CheckTokenFilter> registration = new FilterRegistrationBean<>(checkTokenFilter);
        registration.setEnabled(false);
        return registration;
    }

    //注入AuthenticationManager
    @Bean
    public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

}
