package org.example.pizzaworkflow.wf;

import io.temporal.activity.ActivityInterface;
import org.example.pizzaworkflow.exceptions.InvalidChargeAmountException;
import org.example.pizzaworkflow.model.Address;
import org.example.pizzaworkflow.model.Bill;
import org.example.pizzaworkflow.model.Distance;
import org.example.pizzaworkflow.model.OrderConfirmation;

@ActivityInterface
public interface PizzaActivities {
  Distance getDistance(Address address);

  OrderConfirmation sendBill(Bill bill) throws InvalidChargeAmountException;
}
