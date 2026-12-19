package com.gerardnantel.grpc.perf;

import com.gerardnantel.grpc.message.MessageParserRegistry;
import com.gerardnantel.grpc.protobuf.ProtoSchema;
import com.gerardnantel.grpc.test.TestService;
import com.gerardnantel.grpc.test.generated.TestProto;
import com.gerardnantel.v1.Foov1;
import com.gerardnantel.v2.Foov2;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the dynamic service performance scenario.
 */
@Configuration
@ConditionalOnProperty(value = "test.server", havingValue = "dynamic")
class DynamicServiceTestConfiguration {
    @Bean
    public TestService testService() {
        return new TestService();
    }

    //    @Bean
    //    public DynamicServiceTestRunner dynamicServiceTestRunner(ApplicationContext applicationContext,
    //                                                             DynamicMessageGenerator messageGenerator) {
    //        return new DynamicServiceTestRunner(applicationContext, testService(), messageGenerator);
    //    }

    @Bean
    ProtoSchema protoSchema() {
        return ProtoSchema.from(TestProto.getDescriptor(), Foov1.getDescriptor(), Foov2.getDescriptor());
    }

    @Bean
    public DynamicMessageGenerator dynamicMessageGenerator(MessageParserRegistry messageParserRegistry) {
        return new DynamicMessageGenerator(messageParserRegistry);
    }
}
