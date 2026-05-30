package ru.tkachenko.businesslogic.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfiguration {
    @Bean
    public ManagedChannel warehouseChannel(){
        return ManagedChannelBuilder
                .forAddress("storage-service-app", 9090)
                .usePlaintext()
                .build();
    }
}
