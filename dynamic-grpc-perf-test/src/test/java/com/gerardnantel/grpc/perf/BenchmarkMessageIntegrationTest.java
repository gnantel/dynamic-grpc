package com.gerardnantel.grpc.perf;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifies the benchmark payload parses through generated and descriptor-backed dynamic mappings.
 */
@SpringBootTest(
        classes = Application.class,
        properties = {
                "test.server=dynamic",
                "spring.grpc.server.port=0"
        }
)
class BenchmarkMessageIntegrationTest {
    @Autowired
    private DynamicMessageGenerator dynamicMessageGenerator;

    @Test
    void parsesBenchmarkPayload() throws Exception {
        assertNotNull(new GeneratedMessageGenerator().generate());
        assertNotNull(dynamicMessageGenerator.generate());
    }
}
