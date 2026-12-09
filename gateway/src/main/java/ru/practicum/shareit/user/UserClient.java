package ru.practicum.shareit.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.util.DefaultUriBuilderFactory;
import ru.practicum.shareit.client.BaseClient;
import ru.practicum.shareit.user.dto.UserGatewayRequestDto;

@Service
public class UserClient extends BaseClient {
    private static final String API_PREFIX = "/users";

    @Autowired
    public UserClient(@Value("${shareit.server.url}") String serverUrl, RestTemplateBuilder builder) {
        super(
                builder
                        .uriTemplateHandler(new DefaultUriBuilderFactory(serverUrl + API_PREFIX))
                        .requestFactory(() -> new HttpComponentsClientHttpRequestFactory())
                        .build()
        );
    }

    // GET /users
    public ResponseEntity<Object> getUsers() {
        return get("");
    }

    // GET /users/{userId}
    public ResponseEntity<Object> getUser(long userId) {
        return get("/" + userId);
    }

    // POST /users
    public ResponseEntity<Object> createUser(UserGatewayRequestDto requestDto) {
        return post("", requestDto);
    }

    // PATCH /users/{userId}
    public ResponseEntity<Object> updateUser(long userId, UserGatewayRequestDto requestDto) {
        return patch("/" + userId, requestDto);
    }

    // DELETE /users/{userId}
    public ResponseEntity<Object> deleteUser(long userId) {
        return delete("/" + userId);
    }
}
