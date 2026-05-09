package uk.ac.rhul.cs2810.backend.model;

/**
 * Pending: A customer has placed an order.
 * Confirmed: Wait start have confirmed the order.
 * Acknowledged: Kitchen staff have acknowledged the order and begun preparing it.
 * Prepared: Meal is ready for delivery.
 * Delivered: Wait staff have delivered the order.
 * Closed: The order has been paid for and is now closed.
 * Canceled: The order was canceled.
 * Error: There is an issue with the order and wait staff should contact the customer to revise it.
 *
 */

public enum Status {
  PENDING, CONFIRMED, ACKNOWLEDGED, PREPARED, DELIVERED, CLOSED, CANCELED, ERROR
}