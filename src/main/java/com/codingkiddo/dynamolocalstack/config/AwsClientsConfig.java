package com.codingkiddo.dynamolocalstack.config;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sqs.SqsClient;

@Configuration
public class AwsClientsConfig {

	@Bean
	DynamoDbClient dynamoDbClient(@Value("${app.aws.endpoint}") String endpoint,
			@Value("${app.aws.region}") String region, @Value("${app.aws.accessKey}") String accessKey,
			@Value("${app.aws.secretKey}") String secretKey) {
		return DynamoDbClient.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region))
				.credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
				.build();
	}

	@Bean
	SqsClient sqsClient(@Value("${app.aws.endpoint}") String endpoint, @Value("${app.aws.region}") String region,
			@Value("${app.aws.accessKey}") String accessKey, @Value("${app.aws.secretKey}") String secretKey) {
		return SqsClient.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region))
				.credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
				.build();
	}
}
