package org.example.pizzaworkflow.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PizzaOrder {
  private String orderNumber;
  private Customer customer;
  private List<Pizza> items;
  private boolean isDelivery;
  private Address address;
}
