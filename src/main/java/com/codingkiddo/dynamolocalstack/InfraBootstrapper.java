package com.codingkiddo.dynamolocalstack;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.QueueDoesNotExistException;

@Configuration
public class InfraBootstrapper {

	@Bean
	ApplicationRunner ensureInfra(DynamoDbClient dynamo, SqsClient sqs, @Value("${app.sqs.queueName}") String queueName,
			@Value("${app.dynamodb.tableName}") String tableName) {
		return args -> {
			// --- SQS: create queue if missing ---
			String queueUrl;
			try {
				queueUrl = sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();
			} catch (QueueDoesNotExistException e) {
				sqs.createQueue(CreateQueueRequest.builder().queueName(queueName).build());
				queueUrl = sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();
			}

			// --- DynamoDB: create table if missing ---
			try {
				dynamo.describeTable(DescribeTableRequest.builder().tableName(tableName).build());
			} catch (ResourceNotFoundException e) {
				dynamo.createTable(CreateTableRequest.builder().tableName(tableName)
						.attributeDefinitions(AttributeDefinition.builder().attributeName("orderId")
								.attributeType(ScalarAttributeType.S).build())
						.keySchema(KeySchemaElement.builder().attributeName("orderId").keyType(KeyType.HASH).build())
						.billingMode(BillingMode.PAY_PER_REQUEST).build());

				dynamo.waiter().waitUntilTableExists(DescribeTableRequest.builder().tableName(tableName).build());
			}

			System.out.println("Infra ready. queueUrl=" + queueUrl + ", table=" + tableName);
		};
	}
}
