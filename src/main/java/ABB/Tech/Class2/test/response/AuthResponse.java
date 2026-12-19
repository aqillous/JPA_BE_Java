package ABB.Tech.Class2.test.response;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long accessExpiresIn,
        String refreshToken,
        long refreshExpiresIn
) {

    @Override
    public String toString() {
        return "AuthResponse[tokenType=" + tokenType + ", accessToken=***, refreshToken=***]";
    }

}