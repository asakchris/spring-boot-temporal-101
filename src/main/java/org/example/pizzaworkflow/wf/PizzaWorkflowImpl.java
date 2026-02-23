package org.example.pizzaworkflow.wf;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.Workflow;
import java.time.Duration;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.example.pizzaworkflow.exceptions.InvalidChargeAmountException;
import org.example.pizzaworkflow.exceptions.OutOfServiceAreaException;
import org.example.pizzaworkflow.model.Address;
import org.example.pizzaworkflow.model.Bill;
import org.example.pizzaworkflow.model.Customer;
import org.example.pizzaworkflow.model.Distance;
import org.example.pizzaworkflow.model.OrderConfirmation;
import org.example.pizzaworkflow.model.Pizza;
import org.example.pizzaworkflow.model.PizzaOrder;

@Slf4j
public class PizzaWorkflowImpl implements PizzaWorkflow {
  ActivityOptions options =
      ActivityOptions.newBuilder()
          .setStartToCloseTimeout(Duration.ofSeconds(5))
          .setRetryOptions(
              RetryOptions.newBuilder().setMaximumInterval(Duration.ofSeconds(10)).build())
          .build();

  private final PizzaActivities activities =
      Workflow.newActivityStub(PizzaActivities.class, options);

  @Override
  public OrderConfirmation orderPizza(PizzaOrder order) {

    String orderNumber = order.getOrderNumber();
    Customer customer = order.getCustomer();
    List<Pizza> items = order.getItems();
    boolean isDelivery = order.isDelivery();
    Address address = order.getAddress();

    log.info("orderPizza Workflow Invoked");

    int totalPrice = 0;
    for (Pizza pizza : items) {
      totalPrice += pizza.getPrice();
    }

    Distance distance;
    try {
      distance = activities.getDistance(address);
    } catch (NullPointerException e) {
      log.error("Unable to get distance");
      throw new NullPointerException("Unable to get distance");
    }

    if (isDelivery && (distance.getKilometers() > 25)) {
      log.error("Customer lives outside the service area");
      throw ApplicationFailure.newFailure(
          "Customer lives outside the service area", OutOfServiceAreaException.class.getName());
    }

    log.info("distance is {}", distance.getKilometers());

    // Use a short Timer duration here to simulate the passage of time
    // while avoiding delaying the exercise.
    Workflow.sleep(Duration.ofSeconds(3));

    Bill bill = new Bill(customer.getCustomerID(), orderNumber, "Pizza", totalPrice);

    OrderConfirmation confirmation;
    try {
      confirmation = activities.sendBill(bill);
    } catch (InvalidChargeAmountException e) {
      log.error("Unable to bill customer");
      throw Workflow.wrap(new InvalidChargeAmountException("Unable to bill customer"));
    }

    return confirmation;
  }
}
