package io.github.oliesta.acb.ledger;

/** An event to add. The data is written as JSON, so it must never hold personal information (LED-012). */
public record NewEvent(String type, Object data) {}
