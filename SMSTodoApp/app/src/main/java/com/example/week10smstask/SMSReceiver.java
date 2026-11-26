package com.example.week10smstask;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

/**
 * BroadcastReceiver that listens for incoming SMS messages.
 * If the message body starts with "TODO" (case-insensitive),
 * it extracts the task text, saves it to SQLite, and notifies MainActivity.
 */
public class SMSReceiver extends BroadcastReceiver {

    private static final String TAG = "SMSReceiver";
    private static final String KEYWORD = "todo";   // case-insensitive

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;
        if (!"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) return;

        Bundle extras = intent.getExtras();
        if (extras == null) return;

        Object[] pdus = (Object[]) extras.get("pdus");
        if (pdus == null || pdus.length == 0) return;

        StringBuilder fullMessage = new StringBuilder();
        String sender = null;

        for (Object pdu : pdus) {
            SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu);
            if (smsMessage == null) continue;

            String body = smsMessage.getMessageBody();
            if (body != null) {
                fullMessage.append(body);
            }
            if (sender == null) {
                sender = smsMessage.getOriginatingAddress();
            }
        }

        String messageBody = fullMessage.toString().trim();
        Log.i(TAG, "Received SMS from " + sender + ": " + messageBody);

        // Check if message starts with "TODO" (case-insensitive)
        if (messageBody.toLowerCase().startsWith(KEYWORD)) {
            // Remove the keyword and any following separators (: - — space)
            String task = messageBody.substring(KEYWORD.length()).trim();
            task = task.replaceFirst("^[:\\-—\\s]+", "").trim();

            if (task.isEmpty()) {
                Log.w(TAG, "Task text is empty after removing keyword, ignored.");
                return;
            }

            // Insert into SQLite database
            MySQLiteOpenHelper helper = new MySQLiteOpenHelper(context);
            SQLiteDatabase db = helper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put(MySQLiteOpenHelper.COL_TASK, task);
            values.put(MySQLiteOpenHelper.COL_DONE, 0);
            values.put(MySQLiteOpenHelper.COL_CREATED, System.currentTimeMillis());

            long id = db.insert(MySQLiteOpenHelper.TABLE_NAME, null, values);
            db.close();

            Log.i(TAG, "Task saved successfully, id = " + id + ", content = " + task);

            // Notify MainActivity to refresh the list
            SMSTaskStatusRepository.getInstance().post("refresh_task");
        }
    }
}
