package org.example.pizzaworkflow.controller;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.example.pizzaworkflow.model.OrderConfirmation;
import org.example.pizzaworkflow.model.PizzaOrder;
import org.example.pizzaworkflow.wf.Constants;
import org.example.pizzaworkflow.wf.PizzaWorkflow;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pizza")
public class PizzaOrderController {

    private final WorkflowClient workflowClient;

    public PizzaOrderController(WorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    @PostMapping("/order")
    public OrderConfirmation orderPizza(@RequestBody PizzaOrder order) {
        String workflowId = String.format("pizza-workflow-order-%s", order.getOrderNumber());

        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setWorkflowId(workflowId)
                .setTaskQueue(Constants.TASK_QUEUE_NAME)
                .build();

        PizzaWorkflow workflow = workflowClient.newWorkflowStub(PizzaWorkflow.class, options);

        return workflow.orderPizza(order);
    }
}

