package org.example.pizzaworkflow.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Bill {
  private int customerID;
  private String orderNumber;
  private String description;
  private int amount;
}
