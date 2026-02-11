package com.codingkiddo.dynamolocalstack.worker;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.codingkiddo.dynamolocalstack.model.OrderEvent;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class OrderConsumer {

  private final SqsClient sqs;
  private final DynamoDbClient dynamo;
  private final ObjectMapper mapper;
  private final String queueName;
  private final String tableName;

  public OrderConsumer(SqsClient sqs, DynamoDbClient dynamo, ObjectMapper mapper,
                       @Value("${app.sqs.queueName}") String queueName,
                       @Value("${app.dynamodb.tableName}") String tableName) {
    this.sqs = sqs;
    this.dynamo = dynamo;
    this.mapper = mapper;
    this.queueName = queueName;
    this.tableName = tableName;
  }

  @Scheduled(fixedDelay = 1000)
  public void poll() throws Exception {
    String queueUrl = sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();

    ReceiveMessageResponse resp = sqs.receiveMessage(ReceiveMessageRequest.builder()
        .queueUrl(queueUrl)
        .maxNumberOfMessages(10)
        .waitTimeSeconds(2)
        .visibilityTimeout(30)
        .build());

    for (Message msg : resp.messages()) {
      OrderEvent event = mapper.readValue(msg.body(), OrderEvent.class);

      Map<String, AttributeValue> item = Map.of(
          "orderId", AttributeValue.fromS(event.orderId()),
          "userId", AttributeValue.fromS(event.userId()),
          "amount", AttributeValue.fromN(event.amount().toPlainString()),
          "createdAt", AttributeValue.fromS(Instant.now().toString())
      );

      dynamo.putItem(PutItemRequest.builder()
          .tableName(tableName)
          .item(item)
          .build());

      sqs.deleteMessage(DeleteMessageRequest.builder()
          .queueUrl(queueUrl)
          .receiptHandle(msg.receiptHandle())
          .build());
    }
  }
}
