package org.example.pizzaworkflow.wf;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import org.example.pizzaworkflow.model.OrderConfirmation;
import org.example.pizzaworkflow.model.PizzaOrder;

@WorkflowInterface
public interface PizzaWorkflow {
  @WorkflowMethod
  OrderConfirmation orderPizza(PizzaOrder order);
}
