package dev.liaskarllate.finmathly.calculation.queue;

import java.util.List;

interface MessageReceiver {

    /**
     * Returns the messages that the queue hands over now, after waiting for
     * one if it is empty. The list is empty when none came. The queue hides
     * each message from the other consumers until it is deleted, and shows
     * it again if a timeout expires first.
     */
    List<ReceivedMessage> receive();

    /** Deletes a message that was processed, so that the queue does not deliver it again. */
    void delete(ReceivedMessage message);
}
