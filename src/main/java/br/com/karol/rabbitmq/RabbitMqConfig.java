package br.com.karol.rabbitmq;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeoutException;

public final class RabbitMqConfig {

    public static final String EXCHANGE_NAME = "Cardapio";
    public static final String QUEUE_MCDONNALDS = "MCDonnalds";
    public static final String QUEUE_BURGUER_KING = "BurguerKing";
    public static final String QUEUE_KOMIKETO = "Komiketo";
    public static final String QUEUE_BULDOGS = "Buldogs";

    private RabbitMqConfig() {
    }

    public static Connection newConnection() throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(getEnv("RABBITMQ_HOST", "localhost"));
        factory.setPort(Integer.parseInt(getEnv("RABBITMQ_PORT", "5672")));
        factory.setUsername(getEnv("RABBITMQ_USER", "guest"));
        factory.setPassword(getEnv("RABBITMQ_PASSWORD", "guest"));
        factory.setVirtualHost(getEnv("RABBITMQ_VHOST", "/"));
        return factory.newConnection("java-rabbitmq-n23");
    }

    public static void declareTopology(Channel channel) throws IOException {
        channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.HEADERS, true);

        declareQueueWithBinding(channel, QUEUE_MCDONNALDS, "mcdonnalds");
        declareQueueWithBinding(channel, QUEUE_BURGUER_KING, "burguerKing");
        declareQueueWithBinding(channel, QUEUE_KOMIKETO, "komiketo");
        declareQueueWithBinding(channel, QUEUE_BULDOGS, "buldogs");
    }

    public static void purgeQueues(Channel channel) throws IOException {
        channel.queuePurge(QUEUE_MCDONNALDS);
        channel.queuePurge(QUEUE_BURGUER_KING);
        channel.queuePurge(QUEUE_KOMIKETO);
        channel.queuePurge(QUEUE_BULDOGS);
    }

    private static void declareQueueWithBinding(Channel channel, String queueName, String headerKey)
            throws IOException {
        channel.queueDeclare(queueName, true, false, false, null);
        channel.queueBind(
                queueName,
                EXCHANGE_NAME,
                "",
                Map.of(
                        "x-match", "all",
                        headerKey, "true"
                )
        );
    }

    private static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
