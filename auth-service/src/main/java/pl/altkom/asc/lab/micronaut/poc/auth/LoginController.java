package pl.altkom.asc.lab.micronaut.poc.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final InsuranceAgentJWTClaimsSetGenerator jwtGenerator;
    private final CustomBearerTokenRenderer tokenRenderer;

    public LoginController(AuthenticationManager authenticationManager,
                          InsuranceAgentJWTClaimsSetGenerator jwtGenerator,
                          CustomBearerTokenRenderer tokenRenderer) {
        this.authenticationManager = authenticationManager;
        this.jwtGenerator = jwtGenerator;
        this.tokenRenderer = tokenRenderer;
    }

    @PostMapping("/login")
    public CustomBearerAccessRefreshToken login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        InsuranceAgentDetails agentDetails = (InsuranceAgentDetails) authentication.getPrincipal();
        String accessToken = jwtGenerator.generateToken(agentDetails);
        
        return tokenRenderer.render(agentDetails, 86400, accessToken, null);
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public LoginRequest() {}

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
