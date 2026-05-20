package br.com.karol.rabbitmq;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.GetResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;

public class CardapioValidation {

    public static void main(String[] args) throws IOException, TimeoutException {
        try (Connection connection = RabbitMqConfig.newConnection();
             Channel channel = connection.createChannel()) {
            RabbitMqConfig.declareTopology(channel);

            Map<String, List<String>> receivedMessages = new LinkedHashMap<>();
            receivedMessages.put(RabbitMqConfig.QUEUE_MCDONNALDS, drainQueue(channel, RabbitMqConfig.QUEUE_MCDONNALDS));
            receivedMessages.put(RabbitMqConfig.QUEUE_BURGUER_KING, drainQueue(channel, RabbitMqConfig.QUEUE_BURGUER_KING));
            receivedMessages.put(RabbitMqConfig.QUEUE_KOMIKETO, drainQueue(channel, RabbitMqConfig.QUEUE_KOMIKETO));
            receivedMessages.put(RabbitMqConfig.QUEUE_BULDOGS, drainQueue(channel, RabbitMqConfig.QUEUE_BULDOGS));

            Map<String, List<String>> expectedMessages = Map.of(
                    RabbitMqConfig.QUEUE_MCDONNALDS, List.of("Mensagem 1"),
                    RabbitMqConfig.QUEUE_BURGUER_KING, List.of("Mensagem 2", "Mensagem 4"),
                    RabbitMqConfig.QUEUE_KOMIKETO, List.of("Mensagem 2", "Mensagem 4"),
                    RabbitMqConfig.QUEUE_BULDOGS, List.of("Mensagem 1", "Mensagem 3", "Mensagem 4")
            );

            boolean valid = true;
            for (Map.Entry<String, List<String>> entry : expectedMessages.entrySet()) {
                String queue = entry.getKey();
                List<String> expected = entry.getValue();
                List<String> received = receivedMessages.get(queue);
                System.out.printf("%s recebeu: %s%n", queue, received);
                if (!received.equals(expected)) {
                    valid = false;
                    System.err.printf("Fila %s divergente. Esperado=%s Obtido=%s%n", queue, expected, received);
                }
            }

            if (!valid) {
                throw new IllegalStateException("Validacao falhou. As filas nao receberam as mensagens esperadas.");
            }

            System.out.println("Validacao concluida com sucesso.");
        }
    }

    private static List<String> drainQueue(Channel channel, String queueName) throws IOException {
        List<String> messages = new ArrayList<>();
        while (true) {
            GetResponse response = channel.basicGet(queueName, true);
            if (response == null) {
                break;
            }
            String body = new String(response.getBody(), StandardCharsets.UTF_8);
            String messageId = response.getProps().getMessageId();
            messages.add(messageId);
            System.out.printf("Consumida da fila %s: %s - %s%n", queueName, messageId, body);
        }
        return messages;
    }
}
