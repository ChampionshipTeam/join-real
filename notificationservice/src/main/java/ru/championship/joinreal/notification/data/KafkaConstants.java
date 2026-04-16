package ru.championship.joinreal.notification.data;

public class KafkaConstants {
    public final static String EVENT_TOPIC_NAME = "event-topic";
    public final static String APPLICATION_TOPIC_NAME = "application-topic";
    public final static String SUBSCRIPTION_TOPIC_NAME = "subscription-topic";

    public final static String APPLICATION_GROUP_ID = "application-group";
    public final static String EVENT_GROUP_ID = "event-group";
    public final static String SUBSCRIPTION_GROUP_ID = "subscription-group";

    public final static String APPLICATION_CONTAINER_FACTORY_NAME = "applicationContainerFactory";
    public final static String EVENT_CONTAINER_FACTORY_NAME = "eventContainerFactory";
    public final static String SUBSCRIPTION_CONTAINER_FACTORY_NAME = "subscriptionContainerFactory";

    public final static String NUMBER_ATTEMPTS_FOR_RETRY = "4";
    public final static int VALUE_DELAY_FOR_BACKOFF = 1000;
    public final static double VALUE_MULTIPLIER_FOR_BACKOFF = 2.0;
}
