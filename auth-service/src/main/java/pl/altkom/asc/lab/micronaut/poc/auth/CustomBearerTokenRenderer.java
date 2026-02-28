package pl.altkom.asc.lab.micronaut.poc.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
public class CustomBearerTokenRenderer {

    private static final String BEARER_TOKEN_TYPE = "Bearer";

    public CustomBearerAccessRefreshToken render(InsuranceAgentDetails userDetails, 
                                                   Integer expiresIn, 
                                                   String accessToken, 
                                                   String refreshToken) {
        if (userDetails != null) {
            List<String> roleNames = new ArrayList<>();
            for (GrantedAuthority auth : userDetails.getAuthorities()) {
                roleNames.add(auth.getAuthority().replace("ROLE_", ""));
            }
            
            return new CustomBearerAccessRefreshToken(
                    userDetails.getUsername(),
                    roleNames,
                    expiresIn,
                    accessToken,
                    refreshToken,
                    BEARER_TOKEN_TYPE,
                    userDetails.getAvatarUrl()
            );
        }

        return new CustomBearerAccessRefreshToken();
    }
}
