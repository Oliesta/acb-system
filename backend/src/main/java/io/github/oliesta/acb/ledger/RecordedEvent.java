package io.github.oliesta.acb.ledger;

import java.time.Instant;
import tools.jackson.databind.JsonNode;

/** An event read from the history. */
public record RecordedEvent(long seq, String type, String contract, Instant recordedAt, JsonNode data) {}
