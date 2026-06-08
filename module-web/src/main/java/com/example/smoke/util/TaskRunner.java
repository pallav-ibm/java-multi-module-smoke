package com.example.smoke.util;

import com.example.smoke.service.LegacyService;
import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Callable;

/**
 * Utility class demonstrating patterns needing modernization:
 * - Missing @Override annotations on interface implementations
 * - Explicit generic types -> diamond operator
 * - Legacy queue patterns
 * - Closeable resource handling
 */
public class TaskRunner implements Runnable, Callable<String>, Closeable {

    // Legacy pattern: explicit generic types - should use diamond operator
    private List<Runnable> pendingTasks = new ArrayList<Runnable>();
    private Queue<String> taskNames = new LinkedList<String>();

    private final LegacyService service;
    private volatile boolean running = false;

    public TaskRunner(LegacyService service) {
        this.service = service;
    }

    /**
     * Missing @Override - implements Runnable.run()
     */
    public void run() {
        running = true;
        while (running && !pendingTasks.isEmpty()) {
            Runnable task = pendingTasks.remove(0);
            String name = taskNames.poll();
            try {
                task.run();
                System.out.println("Completed task: " + name);
            } catch (Exception e) {
                System.err.println("Task failed: " + name + " - " + e.getMessage());
            }
        }
        running = false;
    }

    /**
     * Missing @Override - implements Callable.call()
     */
    public String call() throws Exception {
        run();
        return "Processed " + pendingTasks.size() + " tasks";
    }

    /**
     * Missing @Override - implements Closeable.close()
     */
    public void close() throws IOException {
        running = false;
        pendingTasks.clear();
        taskNames.clear();
    }

    public void addTask(String name, Runnable task) {
        pendingTasks.add(task);
        taskNames.add(name);
    }

    public boolean isRunning() {
        return running;
    }

    /**
     * Inner class implementing Comparable - missing @Override on compareTo
     */
    public static class TaskPriority implements Comparable<TaskPriority> {
        private final String name;
        private final int priority;

        public TaskPriority(String name, int priority) {
            this.name = name;
            this.priority = priority;
        }

        /**
         * Missing @Override
         */
        public int compareTo(TaskPriority other) {
            return Integer.compare(this.priority, other.priority);
        }

        public String getName() {
            return name;
        }

        public int getPriority() {
            return priority;
        }

        /**
         * Missing @Override
         */
        public String toString() {
            return "TaskPriority{name='" + name + "', priority=" + priority + "}";
        }

        /**
         * Missing @Override
         */
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            TaskPriority that = (TaskPriority) obj;
            return priority == that.priority && name.equals(that.name);
        }

        /**
         * Missing @Override
         */
        public int hashCode() {
            return 31 * name.hashCode() + priority;
        }
    }

    /**
     * Missing @Override on Object methods
     */
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("TaskRunner{");
        sb.append("pendingTasks=").append(pendingTasks.size());
        sb.append(", running=").append(running);
        sb.append("}");
        return sb.toString();
    }

    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TaskRunner that = (TaskRunner) obj;
        return running == that.running && pendingTasks.size() == that.pendingTasks.size();
    }

    public int hashCode() {
        return 31 * pendingTasks.size() + (running ? 1 : 0);
    }
}
