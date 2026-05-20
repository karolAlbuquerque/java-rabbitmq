package br.com.karol.rabbitmq;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.GetResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

public class CardapioConsumer {

    public static void main(String[] args) throws IOException, TimeoutException {
        try (Connection connection = RabbitMqConfig.newConnection();
             Channel channel = connection.createChannel()) {
            RabbitMqConfig.declareTopology(channel);

            consumeQueue(channel, RabbitMqConfig.QUEUE_MCDONNALDS);
            consumeQueue(channel, RabbitMqConfig.QUEUE_BURGUER_KING);
            consumeQueue(channel, RabbitMqConfig.QUEUE_KOMIKETO);
            consumeQueue(channel, RabbitMqConfig.QUEUE_BULDOGS);
        }
    }

    private static void consumeQueue(Channel channel, String queueName) throws IOException {
        System.out.printf("%nConsumindo fila %s%n", queueName);

        boolean receivedAnyMessage = false;
        while (true) {
            GetResponse response = channel.basicGet(queueName, true);
            if (response == null) {
                break;
            }

            receivedAnyMessage = true;
            String messageId = response.getProps().getMessageId();
            String body = new String(response.getBody(), StandardCharsets.UTF_8);
            System.out.printf("Fila %s recebeu %s: %s%n", queueName, messageId, body);
        }

        if (!receivedAnyMessage) {
            System.out.printf("Fila %s nao possui mensagens.%n", queueName);
        }
    }
}
