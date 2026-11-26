# Broadcast Receiver Experiment (SMS Demo)

This project is an Android experiment focused on **BroadcastReceiver**.

## Experiment Goal

Master the use of **BroadcastReceiver** by monitoring system SMS broadcasts.

## How it works

1. `SMSReceiver` (BroadcastReceiver) is registered in `AndroidManifest.xml`
2. When an SMS arrives, the system sends `android.provider.Telephony.SMS_RECEIVED`
3. The receiver intercepts the message
4. If the message starts with **TODO**, the content is saved into SQLite
5. The receiver notifies `MainActivity` through `LiveData` so the UI refreshes automatically

## Key Files

| File | Role |
|------|------|
| `SMSReceiver.java` | Core BroadcastReceiver – listens for SMS |
| `AndroidManifest.xml` | Registers the receiver + permissions |
| `SMSTaskStatusRepository.java` | Communication between Receiver and Activity |
| `MainActivity.java` | Displays the received tasks |
| `MySQLiteOpenHelper.java` | Local database storage |

## Testing

```bash
# Emulator
adb emu sms send 10086 "TODO Buy milk"
adb emu sms send 10086 "TODO Finish homework"
adb emu sms send 10086 "Hello"          # ignored (no TODO prefix)
```

## Points to understand (for experiment report)

1. How to register a BroadcastReceiver in the Manifest
2. How to extract SMS content from the Intent (`pdus`)
3. How different components communicate (Receiver → Activity)
4. Why we use `LiveData` / Singleton instead of starting Activity directly
5. Runtime permission handling for `RECEIVE_SMS`

## Package

`com.example.week10smstask`
