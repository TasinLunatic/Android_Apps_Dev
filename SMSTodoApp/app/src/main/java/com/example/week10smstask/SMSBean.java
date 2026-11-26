package com.example.week10smstask;

/**
 * Data model for a TODO task received via SMS.
 */
public class SMSBean {

    private int id;
    private String task;
    private int done;          // 0 = not done, 1 = done
    private long createdAt;

    public SMSBean() {
    }

    public SMSBean(int id, String task, int done) {
        this.id = id;
        this.task = task;
        this.done = done;
        this.createdAt = System.currentTimeMillis();
    }

    public SMSBean(int id, String task, int done, long createdAt) {
        this.id = id;
        this.task = task;
        this.done = done;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public int getDone() {
        return done;
    }

    public void setDone(int done) {
        this.done = done;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isDone() {
        return done == 1;
    }
}
