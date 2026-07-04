package com.spcmute.todoapp.service;

public class TaskStats {

    private final int total;
    private final int pending;
    private final int inProgress;
    private final int done;
    private final int overdue;

    public TaskStats(int total, int pending, int inProgress, int done, int overdue) {
        this.total = total;
        this.pending = pending;
        this.inProgress = inProgress;
        this.done = done;
        this.overdue = overdue;
    }

    public int getTotal() {
        return total;
    }

    public int getPending() {
        return pending;
    }

    public int getInProgress() {
        return inProgress;
    }

    public int getDone() {
        return done;
    }

    public int getOverdue() {
        return overdue;
    }
}
