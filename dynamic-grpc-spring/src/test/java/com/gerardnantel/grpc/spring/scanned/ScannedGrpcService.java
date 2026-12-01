package com.gerardnantel.grpc.spring.scanned;

import com.gerardnantel.grpc.GrpcService;
import com.gerardnantel.grpc.test.TestService;
import org.springframework.stereotype.Service;

/**
 * Provides a component-scanned dynamic gRPC service for auto-configuration tests.
 */
@Service
@GrpcService(name = "com.gerardnantel.ScannedTest")
public class ScannedGrpcService extends TestService {
}
