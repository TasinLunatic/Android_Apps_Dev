package com.example.week10smstask;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_SMS = 1001;

    private RecyclerView recyclerView;
    private LinearLayout emptyState;
    private FloatingActionButton fabAdd;
    private TaskAdapter adapter;
    private final List<SMSBean> taskList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recyclerView);
        emptyState = findViewById(R.id.emptyState);
        fabAdd = findViewById(R.id.fabAdd);

        adapter = new TaskAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showAddTaskDialog());

        requestSmsPermission();

        SMSTaskStatusRepository.getInstance().getStatus().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String s) {
                refreshTaskList();
            }
        });

        refreshTaskList();
    }

    // ==================== Add Task Form ====================
    private void showAddTaskDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);

        final EditText etTitle = dialogView.findViewById(R.id.etTitle);
        final EditText etDetails = dialogView.findViewById(R.id.etDetails);
        final EditText etPhone = dialogView.findViewById(R.id.etPhone);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("New Task")
                .setView(dialogView)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String title = etTitle.getText().toString().trim();
                String details = etDetails.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();

                if (TextUtils.isEmpty(title)) {
                    etTitle.setError("Please enter at least a title");
                    etTitle.requestFocus();
                    return;
                }

                String taskContent;
                if (TextUtils.isEmpty(details)) {
                    taskContent = title;
                } else {
                    taskContent = title + "\n" + details;
                }

                // 1. Save to database
                saveManualTask(taskContent);

                // 2. Send SMS if phone number is entered
                if (!TextUtils.isEmpty(phone)) {
                    sendTaskSms(phone, title, details);
                }

                Toast.makeText(MainActivity.this, "Task saved", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void saveManualTask(String taskContent) {
        MySQLiteOpenHelper helper = new MySQLiteOpenHelper(this);
        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(MySQLiteOpenHelper.COL_TASK, taskContent);
        values.put(MySQLiteOpenHelper.COL_DONE, 0);
        values.put(MySQLiteOpenHelper.COL_CREATED, System.currentTimeMillis());

        db.insert(MySQLiteOpenHelper.TABLE_NAME, null, values);
        db.close();

        refreshTaskList();
    }

    /**
     * Send SMS with task info to the given phone number
     */
    private void sendTaskSms(String phoneNumber, String title, String details) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, 2001);
            Toast.makeText(this, "Please grant SMS permission, then try again", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            // Clean phone number
            String cleanNumber = phoneNumber.replaceAll("[\\s\\-()]", "");

            // Build message
            StringBuilder sb = new StringBuilder();
            sb.append("TODO Task\n");
            sb.append("---------\n");
            sb.append("Title: ").append(title).append("\n");

            if (!TextUtils.isEmpty(details)) {
                sb.append("Details: ").append(details).append("\n");
            }

            sb.append("---------\n");
            sb.append("From: Broadcast Receiver App");

            String message = sb.toString();

            SmsManager smsManager = SmsManager.getDefault();

            ArrayList<String> parts = smsManager.divideMessage(message);

            if (parts.size() > 1) {
                smsManager.sendMultipartTextMessage(cleanNumber, null, parts, null, null);
            } else {
                smsManager.sendTextMessage(cleanNumber, null, message, null, null);
            }

            Toast.makeText(this, "SMS sent to " + cleanNumber, Toast.LENGTH_LONG).show();
            Log.i("MainActivity", "SMS sent successfully to: " + cleanNumber);
            Log.i("MainActivity", "Message content:\n" + message);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("MainActivity", "SMS Error: " + e.getMessage());
        }
    }

    // ==================== Permission ====================
    private void requestSmsPermission() {
        List<String> permissionsNeeded = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.RECEIVE_SMS);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_SMS);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.SEND_SMS);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]), REQUEST_SMS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SMS) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (!allGranted) {
                Toast.makeText(this, "SMS permission is required", Toast.LENGTH_LONG).show();
            }
        }
    }

    // ==================== Database & List ====================
    private void refreshTaskList() {
        taskList.clear();

        MySQLiteOpenHelper helper = new MySQLiteOpenHelper(this);
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor cursor = db.query(
                MySQLiteOpenHelper.TABLE_NAME,
                new String[]{
                        MySQLiteOpenHelper.COL_ID,
                        MySQLiteOpenHelper.COL_TASK,
                        MySQLiteOpenHelper.COL_DONE,
                        MySQLiteOpenHelper.COL_CREATED
                },
                null, null, null, null,
                MySQLiteOpenHelper.COL_ID + " DESC"
        );

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String task = cursor.getString(1);
            int done = cursor.getInt(2);
            long created = cursor.getLong(3);
            taskList.add(new SMSBean(id, task, done, created));
        }
        cursor.close();
        db.close();

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (taskList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void updateTaskDone(int id, boolean isDone) {
        MySQLiteOpenHelper helper = new MySQLiteOpenHelper(this);
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MySQLiteOpenHelper.COL_DONE, isDone ? 1 : 0);
        db.update(MySQLiteOpenHelper.TABLE_NAME, values,
                MySQLiteOpenHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    private void deleteTask(int id) {
        MySQLiteOpenHelper helper = new MySQLiteOpenHelper(this);
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete(MySQLiteOpenHelper.TABLE_NAME,
                MySQLiteOpenHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        refreshTaskList();
    }

    // ==================== Adapter ====================
    private class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_task, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            SMSBean bean = taskList.get(position);

            holder.tvTask.setText(bean.getTask());

            SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
            holder.tvTime.setText(sdf.format(new Date(bean.getCreatedAt())));

            // Checkbox
            holder.cbDone.setOnCheckedChangeListener(null);
            holder.cbDone.setChecked(bean.isDone());

            if (bean.isDone()) {
                holder.tvTask.setAlpha(0.45f);
                holder.tvTask.setPaintFlags(
                        holder.tvTask.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                holder.tvTask.setAlpha(1.0f);
                holder.tvTask.setPaintFlags(
                        holder.tvTask.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
            }

            holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
                updateTaskDone(bean.getId(), isChecked);
                bean.setDone(isChecked ? 1 : 0);
                notifyItemChanged(holder.getAdapterPosition());
            });

            // Delete button click
            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Task")
                        .setMessage("Are you sure you want to delete this task?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            deleteTask(bean.getId());
                            Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return taskList.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTask, tvTime;
            CheckBox cbDone;
            ImageButton btnDelete;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTask = itemView.findViewById(R.id.tvTask);
                tvTime = itemView.findViewById(R.id.tvTime);
                cbDone = itemView.findViewById(R.id.cbDone);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}