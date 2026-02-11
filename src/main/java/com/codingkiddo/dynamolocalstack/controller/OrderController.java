package com.codingkiddo.dynamolocalstack.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codingkiddo.dynamolocalstack.model.OrderEvent;

import jakarta.validation.Valid;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/orders")
public class OrderController {

	private final SqsClient sqs;
	private final ObjectMapper mapper;
	private final String queueName;

	public OrderController(SqsClient sqs, ObjectMapper mapper, @Value("${app.sqs.queueName}") String queueName) {
		this.sqs = sqs;
		this.mapper = mapper;
		this.queueName = queueName;
	}

	@PostMapping
	public ResponseEntity<?> publish(@RequestBody @Valid OrderEvent event) throws Exception {
		String queueUrl = sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();
		String body = mapper.writeValueAsString(event);

		sqs.sendMessage(SendMessageRequest.builder().queueUrl(queueUrl).messageBody(body).build());

		return ResponseEntity.accepted().body("queued");
	}
}
