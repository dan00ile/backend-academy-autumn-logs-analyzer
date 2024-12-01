package backend.academym.utils;

import java.util.Arrays;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum HttpStatusDescriptions {
    OK(200, "OK"),
    CREATED(201, "Created"),
    NO_CONTENT(204, "No Content"),
    MOVED_PERMANENTLY(301, "Moved Permanently"),
    FOUND(302, "Found"),
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error"),
    BAD_GATEWAY(502, "Bad Gateway"),
    SERVICE_UNAVAILABLE(503, "Service Unavailable"),
    NOT_MODIFIED(304, "Not Modified");

    private final int code;
    private final String description;

    public static String getDescriptionByCode(int code) {
        return Arrays.stream(HttpStatusDescriptions.values())
            .filter(status -> status.code == code)
            .map(HttpStatusDescriptions::description)
            .findFirst()
            .orElse("Неизвестный статус");
    }
}
