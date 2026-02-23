package org.example.pizzaworkflow.config;

import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.example.pizzaworkflow.wf.Constants;
import org.example.pizzaworkflow.wf.PizzaActivities;
import org.example.pizzaworkflow.wf.PizzaWorkflowImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemporalConfig {

    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        return WorkflowServiceStubs.newLocalServiceStubs();
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs workflowServiceStubs) {
        return WorkflowClient.newInstance(workflowServiceStubs);
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient workflowClient) {
        return WorkerFactory.newInstance(workflowClient);
    }

    @Bean(initMethod = "start")
    public Worker worker(WorkerFactory workerFactory, PizzaActivities pizzaActivities) {
        Worker worker = workerFactory.newWorker(Constants.TASK_QUEUE_NAME);
        worker.registerWorkflowImplementationTypes(PizzaWorkflowImpl.class);
        worker.registerActivitiesImplementations(pizzaActivities);
        return worker;
    }
}

