package org.example.pizzaworkflow.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderConfirmation {
  private String orderNumber;
  private String status;
  private String confirmationNumber;
  private long billingTimestamp;
  private int amount;
}
