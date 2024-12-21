package backend.academy.logProcessing;

import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record InitialValues(String fileName, LocalDateTime startDate,
                            LocalDateTime endDate, String filters, String values) {
}
