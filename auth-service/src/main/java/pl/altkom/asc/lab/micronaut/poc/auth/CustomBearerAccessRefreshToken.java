package pl.altkom.asc.lab.micronaut.poc.auth;

import java.util.Collection;

public class CustomBearerAccessRefreshToken {

    private String username;
    private Collection<String> roles;
    private Integer expiresIn;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private String avatar;

    public CustomBearerAccessRefreshToken(String username,
                                          Collection<String> roles,
                                          Integer expiresIn,
                                          String accessToken,
                                          String refreshToken,
                                          String tokenType,
                                          String avatar) {
        this.username = username;
        this.roles = roles;
        this.expiresIn = expiresIn;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = tokenType;
        this.avatar = avatar;
    }

    public CustomBearerAccessRefreshToken() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Collection<String> getRoles() {
        return roles;
    }

    public void setRoles(Collection<String> roles) {
        this.roles = roles;
    }

    public Integer getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Integer expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
