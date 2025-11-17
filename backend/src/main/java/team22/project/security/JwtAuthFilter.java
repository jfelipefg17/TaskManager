 package team22.project.security;

 import jakarta.servlet.FilterChain;
 import jakarta.servlet.ServletException;
 import jakarta.servlet.http.HttpServletRequest;
 import jakarta.servlet.http.HttpServletResponse;
 import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
 import org.springframework.security.core.context.SecurityContextHolder;
 import org.springframework.security.core.userdetails.UserDetails;
 import org.springframework.security.core.userdetails.UserDetailsService;
 import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
 import org.springframework.stereotype.Component;
 import org.springframework.web.filter.OncePerRequestFilter;

 import team22.project.util.JwtUtils;

 import java.io.IOException;

 /**
  * Filter for processing JWT in incoming requests.
  * Extracts and validates JWT, sets authentication in SecurityContext if valid.
  */
 @Component
 public class JwtAuthFilter extends OncePerRequestFilter {

     @Autowired
     private JwtUtils jwtUtils;

     @Autowired
     private UserDetailsService userDetailsService;

     /**
      * Filters the request for JWT.
      * @param request The HTTP request.
      * @param response The HTTP response.
      * @param filterChain The filter chain.
      * @throws ServletException If servlet error.
      * @throws IOException If IO error.
      */
     @Override
     protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

         String authHeader = request.getHeader("Authorization");
         String token = null;
         String username = null;

         if (authHeader != null && authHeader.startsWith("Bearer ")) {
             token = authHeader.substring(7);
             username = jwtUtils.getUserNameFromJwtToken(token);
         }

         if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
             UserDetails userDetails = userDetailsService.loadUserByUsername(username);

             if (jwtUtils.validateJwtToken(token, userDetails.getUsername())) {
                 UsernamePasswordAuthenticationToken authToken =
                         new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                 authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                 SecurityContextHolder.getContext().setAuthentication(authToken);
             }
         }

         filterChain.doFilter(request, response);
     }
 }