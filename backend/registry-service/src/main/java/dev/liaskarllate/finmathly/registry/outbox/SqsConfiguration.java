package dev.liaskarllate.finmathly.registry.outbox;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.SqsClientBuilder;

@Configuration
class SqsConfiguration {

    /**
     * @param endpoint the address of a stand-in for SQS, such as ElasticMQ, or
     *                 an empty text for SQS itself
     */
    @Bean
    SqsClient sqsClient(@Value("${finmathly.sqs.region}") String region, @Value("${finmathly.sqs.endpoint}") String endpoint) {
        SqsClientBuilder sqs = SqsClient.builder().region(Region.of(region));
        if (!endpoint.isBlank()) {
            // A stand-in for SQS checks no credentials, so the service needs none to call it.
            sqs.endpointOverride(URI.create(endpoint)).credentialsProvider(AnonymousCredentialsProvider.create());
        }
        return sqs.build();
    }

    @Bean
    MessagePublisher messagePublisher(SqsClient sqs, @Value("${finmathly.sqs.queue-url}") String queueUrl) {
        return new SqsMessagePublisher(sqs, queueUrl);
    }
}
