package br.com.karol.rabbitmq;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.TimeoutException;

public class CardapioPublisher {

    public static void main(String[] args) throws IOException, TimeoutException {
        try (Connection connection = RabbitMqConfig.newConnection();
             Channel channel = connection.createChannel()) {
            RabbitMqConfig.declareTopology(channel);
            RabbitMqConfig.purgeQueues(channel);

            publishMessage(
                    channel,
                    "Mensagem 1",
                    "Promocao especial para MCDonnalds e Buldogs",
                    Map.of(
                            "mcdonnalds", "true",
                            "buldogs", "true"
                    )
            );

            publishMessage(
                    channel,
                    "Mensagem 2",
                    "Combo direcionado para BurguerKing e Komiketo",
                    Map.of(
                            "burguerKing", "true",
                            "komiketo", "true"
                    )
            );

            publishMessage(
                    channel,
                    "Mensagem 3",
                    "Oferta exclusiva para Buldogs",
                    Map.of("buldogs", "true")
            );

            publishMessage(
                    channel,
                    "Mensagem 4",
                    "Campanha geral para BurguerKing, Komiketo e Buldogs",
                    Map.of(
                            "burguerKing", "true",
                            "komiketo", "true",
                            "buldogs", "true"
                    )
            );
        }
    }

    private static void publishMessage(
            Channel channel,
            String messageId,
            String content,
            Map<String, Object> headers
    ) throws IOException {
        AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                .messageId(messageId)
                .timestamp(java.util.Date.from(Instant.now()))
                .contentType("text/plain")
                .headers(headers)
                .build();

        channel.basicPublish(
                RabbitMqConfig.EXCHANGE_NAME,
                "",
                properties,
                content.getBytes(StandardCharsets.UTF_8)
        );

        System.out.printf("%s enviada com headers %s%n", messageId, headers);
    }
}
