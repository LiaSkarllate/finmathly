package dev.liaskarllate.finmathly.registry.outbox;

/** Where the relay sends the messages of the outboxes, whatever carries them. */
public interface MessagePublisher {

    void publish(String body);
}
