package backend.academy.logProcessing;

import com.datadoghq.sketch.ddsketch.DDSketch;
import com.datadoghq.sketch.ddsketch.DDSketches;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.google.common.util.concurrent.AtomicDouble;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class LogStatProcessor {
    public LogReport generateReport(Stream<LogRecord> logRecords) {
        final DDSketch ddSketch = DDSketches.unboundedDense(0.01);
        final AtomicInteger totalRequests = new AtomicInteger(0);
        final AtomicDouble totalResponseSize = new AtomicDouble(0.0);
        final Map<String, Integer> resourceCounts = new HashMap<>();
        final Map<Integer, Integer> statusCounts = new LinkedHashMap<>();
        final Map<String, Integer> ipCounts = new HashMap<>();
        final Map<String, Integer> userAgentCounts = new HashMap<>();

        logRecords.forEach(record -> {
            totalRequests.addAndGet(1);

            resourceCounts.merge(record.requestUri(), 1, Integer::sum);
            statusCounts.merge(record.status(), 1, Integer::sum);
            ipCounts.merge(record.remoteAddr(), 1, Integer::sum);
            userAgentCounts.merge(record.httpUserAgent(), 1, Integer::sum);

            totalResponseSize.addAndGet(record.bodyBytesSent());

            synchronized (ddSketch) {
                ddSketch.accept(record.bodyBytesSent());
            }
        });

        Map<String, Integer> topIPs = ipCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                (_, b) -> b, LinkedHashMap::new));

        Map<String, Integer> topUserAgents = userAgentCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(3)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                (_, b) -> b, LinkedHashMap::new));

        Map<String, Integer> topResources = resourceCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(10)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                (_, b) -> b, LinkedHashMap::new));

        double averageResponseSize = totalRequests.get() > 0 ? totalResponseSize.get() / totalRequests.get() : 0.0;
        double percentile95;
        if (totalRequests.get() != 0) {
            percentile95 = ddSketch.getValueAtQuantile(0.95);
        } else {
            percentile95 = 0.0;
        }
        return new LogReport(
            totalRequests.get(),
            topResources,
            statusCounts,
            averageResponseSize,
            percentile95,
            topIPs,
            topUserAgents
        );
    }
}
