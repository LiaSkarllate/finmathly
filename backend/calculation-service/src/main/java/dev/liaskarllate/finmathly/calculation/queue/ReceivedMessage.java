package dev.liaskarllate.finmathly.calculation.queue;

/**
 * A message that the queue handed over.
 *
 * @param receipt what the queue asks for to delete this delivery of the message
 */
record ReceivedMessage(String body, String receipt) {
}
