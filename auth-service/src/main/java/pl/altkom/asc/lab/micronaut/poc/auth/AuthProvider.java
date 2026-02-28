package pl.altkom.asc.lab.micronaut.poc.auth;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthProvider implements AuthenticationProvider {

    private final InsuranceAgents insuranceAgents;

    public AuthProvider(InsuranceAgents insuranceAgents) {
        this.insuranceAgents = insuranceAgents;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = (String) authentication.getCredentials();

        Optional<InsuranceAgent> agent = insuranceAgents.findByLogin(username);

        if (agent.isPresent() && agent.get().passwordMatches(password)) {
            InsuranceAgentDetails details = createUserDetails(agent.get());
            return new UsernamePasswordAuthenticationToken(details, password, details.getAuthorities());
        }

        throw new BadCredentialsException("Invalid credentials for user: " + username);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private InsuranceAgentDetails createUserDetails(InsuranceAgent agent) {
        return new InsuranceAgentDetails(agent.getLogin(), agent.getPassword(), agent.getAvatar(), agent.getAvailableProducts());
    }
}
