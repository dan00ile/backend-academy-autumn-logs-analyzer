package backend.academym.logProcessing;

import java.time.LocalDateTime;

public record InitialValues(String fileName, LocalDateTime startDate,
                            LocalDateTime endDate, String filters, String values) {
}
