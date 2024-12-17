package backend.academy.logProcessing;

import lombok.Builder;
import java.time.LocalDateTime;

@Builder
public record InitialValues(String fileName, LocalDateTime startDate,
                            LocalDateTime endDate, String filters, String values) {
}
