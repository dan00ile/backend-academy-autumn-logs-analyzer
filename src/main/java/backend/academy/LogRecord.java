package backend.academy;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class LogRecord {
    private String remoteAddr;
    private String remoteUser;
    private LocalDateTime timeLocal;
    private String requestMethod;
    private String requestUri;
    private String requestProtocol;
    private int status;
    private int bodyBytesSent;
    private String httpReferer;
    private String httpUserAgent;
}
