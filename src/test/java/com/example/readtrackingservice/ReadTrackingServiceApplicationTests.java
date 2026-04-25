package com.example.readtrackingservice;

import com.example.readtrackingservice.controller.CreateMessageRequest;
import com.example.readtrackingservice.service.MessageService;
import com.example.readtrackingservice.service.SlackService;
import com.example.readtrackingservice.storage.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import com.example.readtrackingservice.entities.Message;
import org.junit.jupiter.api.BeforeEach;


import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class ReadTrackingServiceApplicationTests {

	private CustomerStorage customerStorage;
	private MessageStorage messageStorage;
	private ReadMessageStorage readMessageStorage;
	private MessageDeliveryStorage messageDeliveryStorage;
	private SlackService slackService;
	private MessageEngagementStorage messageEngagementStorage;

	private MessageService messageService;

	@BeforeEach
	void setUp() {
		customerStorage = mock(CustomerStorage.class);
		messageStorage = mock(MessageStorage.class);
		readMessageStorage = mock(ReadMessageStorage.class);
		messageDeliveryStorage = mock(MessageDeliveryStorage.class);
		slackService = mock(SlackService.class);
		messageEngagementStorage = mock(MessageEngagementStorage.class);

		messageService = new MessageService(
				customerStorage,
				messageStorage,
				readMessageStorage,
				messageDeliveryStorage,
				messageEngagementStorage,
				slackService

		);
	}

	@Test
	void createMessageAndDeliverToAll_returnsResponse() {
		var req = new CreateMessageRequest("Mesaj test", "Body test");
		var savedMessage = new Message();
		savedMessage.setId(1);

		when(messageStorage.save(org.mockito.ArgumentMatchers.any(Message.class))).thenReturn(savedMessage);
		when(messageDeliveryStorage.deliverToAllCustomers(1)).thenReturn(18);

		var response = messageService.createMessageAndDeliverToAll(req);

		assertThat(response.messageId()).isEqualTo(1);
		assertThat(response.delivered()).isEqualTo(18);
	}

	@Test
	void getStats_returnCorrectValues() {
		long messageId = 1L;

		when(customerStorage.count()).thenReturn(18L);
		when(messageDeliveryStorage.countByMessage_Id(messageId)).thenReturn(18L);
		when(readMessageStorage.countByMessage_Id(messageId)).thenReturn(5L);
		when(messageEngagementStorage.countByMessage_Id(messageId)).thenReturn(1L);

		var stats = messageService.getStats(messageId);

		assertThat(stats.messageId()).isEqualTo(messageId);
		assertThat(stats.read()).isEqualTo(5L);
		assertThat(stats.engaged()).isEqualTo(1L);
		assertThat(stats.delivered()).isEqualTo(18L);
		assertThat(stats.totalCustomers()).isEqualTo(18L);
	}
}