package com.example.smoke.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class TaskRunner {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public <T> T runTask(Callable<T> task) throws ExecutionException, InterruptedException {
        Future<T> future = executor.submit(task);
        return future.get();
    }

    public void shutdown() {
        executor.shutdown();
    }
}