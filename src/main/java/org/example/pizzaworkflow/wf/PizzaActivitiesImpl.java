package org.example.pizzaworkflow.wf;

import io.temporal.activity.Activity;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.example.pizzaworkflow.exceptions.InvalidChargeAmountException;
import org.example.pizzaworkflow.model.Address;
import org.example.pizzaworkflow.model.Bill;
import org.example.pizzaworkflow.model.Distance;
import org.example.pizzaworkflow.model.OrderConfirmation;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PizzaActivitiesImpl implements PizzaActivities {
  @Override
  public Distance getDistance(Address address) {

    log.info("getDistance invoked; determining distance to customer address");

    // this is a simulation, which calculates a fake (but consistent)
    // distance for a customer address based on its length. The value
    // will therefore be different when called with different addresses,
    // but will be the same across all invocations with the same address.

    int kilometers = address.getLine1().length() + address.getLine2().length() - 10;
    if (kilometers < 1) {
      kilometers = 5;
    }

    Distance distance = new Distance(kilometers);

    log.info("getDistance complete: {}", distance.getKilometers());
    return distance;
  }

  @Override
  public OrderConfirmation sendBill(Bill bill) {
    int amount = bill.getAmount();

    log.info("sendBill invoked: customer: {} amount: {}", bill.getCustomerID(), amount);

    int chargeAmount = amount;

    // This month's special offer: Get $5 off all orders over $30
    if (amount > 3000) {
      log.info("Applying discount");

      chargeAmount -= 500; // reduce amount charged by 500 cents
    }

    // reject invalid amounts before calling the payment processor
    if (chargeAmount < 0) {
      log.error("invalid charge amount: {} (must be above zero)", chargeAmount);
      String errorMessage = "invalid charge amount: " + chargeAmount;
      throw Activity.wrap(new InvalidChargeAmountException(errorMessage));
    }

    // pretend we called a payment processing service here
    OrderConfirmation confirmation =
        new OrderConfirmation(
            bill.getOrderNumber(),
            "SUCCESS",
            "P24601",
            Instant.now().getEpochSecond(),
            chargeAmount);

    log.debug("Sendbill complete: Confirmation Number: {}", confirmation.getConfirmationNumber());

    return confirmation;
  }
}
