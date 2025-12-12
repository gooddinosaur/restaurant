package ku.restaurant.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ku.restaurant.service.CustomUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;


import java.io.IOException;


@Component
public class JwtAuthFilter extends OncePerRequestFilter {


    @Autowired
    private JwtUtil jwtUtils;


    @Autowired
    private CustomUserDetailsService userDetailsService;


    // Inject the HandlerExceptionResolver
    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver resolver;


    private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {


        // Wrapped in a try-catch that now delegates to the resolver
        try {
            String jwt = null;


            // Get authorization header and validate
            final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);


            if (authHeader != null && authHeader.startsWith("Bearer "))
                jwt = authHeader.substring(7);


            // Get jwt token and validate
            if (jwt != null) {
                // This now throws an exception if invalid,
                // which will be caught by the catch block below
                jwtUtils.validateJwtToken(jwt);


                String username = jwtUtils.getUsernameFromToken(jwt);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                auth.setDetails(new WebAuthenticationDetailsSource()
                        .buildDetails(request));
                SecurityContextHolder.getContext()
                        .setAuthentication(auth);
            }
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            // Log and delegate the exception to the GlobalExceptionHandler
            logger.warn("Cannot set user authentication: {}", e.getMessage());
            resolver.resolveException(request, response, null, e);
        }
    }
}