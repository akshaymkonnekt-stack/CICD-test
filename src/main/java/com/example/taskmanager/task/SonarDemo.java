package com.example.taskmanager.task;



public class SonarDemo {

    public String getTaskTitle(String title) {

        // Issue 1: Printing directly to console
        System.out.println("Getting task title");

        // Issue 2: Unused local variable
        String unusedVariable = "Hello SonarQube";

        // Issue 3: Incorrect String comparison
        if (title == "") {
            return "No title";
        }
        return title;
    }

    // Issue 4: Too many nested conditions
    public String checkTask(int priority) {

        if (priority > 0) {
            if (priority < 5) {
                if (priority < 3) {
                    return "Low";
                } else {
                    return "Medium";
                }
            } else {
                return "High";
            }
        }

        return "Invalid";
    }
}
