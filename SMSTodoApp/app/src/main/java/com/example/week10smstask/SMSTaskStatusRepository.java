package com.example.week10smstask;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/**
 * Singleton repository used for communication between SMSReceiver and MainActivity.
 * When a new TODO SMS is received, the receiver posts a message here,
 * and MainActivity observes it to refresh the task list.
 */
public class SMSTaskStatusRepository {

    private static final SMSTaskStatusRepository INSTANCE = new SMSTaskStatusRepository();

    private final MutableLiveData<String> statusLiveData = new MutableLiveData<>();

    private SMSTaskStatusRepository() {
    }

    public static SMSTaskStatusRepository getInstance() {
        return INSTANCE;
    }

    public LiveData<String> getStatus() {
        return statusLiveData;
    }

    public void post(String message) {
        statusLiveData.postValue(message);
    }
}
