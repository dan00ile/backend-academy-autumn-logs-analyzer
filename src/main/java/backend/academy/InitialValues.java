package backend.academy;

import java.time.LocalDateTime;

public record InitialValues(String fileName, LocalDateTime startDate, LocalDateTime endDate) {
}
