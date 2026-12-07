package dev.liaskarllate.finmathly.calculation.storage;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;

@Configuration
class DynamoDbConfiguration {

    /**
     * @param endpoint the address of a stand-in for DynamoDB, such as
     *                 DynamoDB local, or an empty text for DynamoDB itself
     */
    @Bean
    DynamoDbClient dynamoDbClient(@Value("${finmathly.dynamodb.region}") String region,
            @Value("${finmathly.dynamodb.endpoint}") String endpoint) {
        DynamoDbClientBuilder dynamoDb = DynamoDbClient.builder().region(Region.of(region));
        if (!endpoint.isBlank()) {
            // A stand-in for DynamoDB checks no credentials, but it refuses a call that carries none.
            dynamoDb.endpointOverride(URI.create(endpoint))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("standin", "standin")));
        }
        return dynamoDb.build();
    }
}
