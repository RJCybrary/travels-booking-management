package com.techwithus.traveldesk.master;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.android.volley.VolleyError;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.techwithus.traveldesk.HomeActivity;

public class jj_utils {

    public static String serverMessage(VolleyError error, String fallback) {
        if (error != null && error.networkResponse != null && error.networkResponse.data != null) {
            try {
                JSONObject json = new JSONObject(new String(error.networkResponse.data));
                if (json.has("Message")) {
                    return json.getString("Message");
                }
            } catch (Exception ignored) {
            }
        }
        return fallback;
    }

    public static void showErrorDialog(Context context, String title, String message) {
        if (context == null) {
            return;
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    public static void showSuccessDialog(Context context, String title, String message, Runnable onOk) {
        if (context == null) {
            return;
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> {
                    if (onOk != null) {
                        onOk.run();
                    }
                })
                .show();
    }
    public static String convertDatFormat(String originalDate) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

        try {
            Date date = inputFormat.parse(originalDate);
            return outputFormat.format(date); // Example: "07.04-2025"
        } catch (ParseException e) {
            e.printStackTrace();
            return originalDate; // Fallback if parsing fails
        }
    }

    public static String formatDate(String originalDate) {
        try {
            SimpleDateFormat fromFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat toFormat = new SimpleDateFormat("d.M.yy", Locale.getDefault());
            Date date = fromFormat.parse(originalDate);
            return toFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return originalDate;
        }
    }

    public static void shareViaWhatsApp(Activity activity, String message) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, message);
        sendIntent.setType("text/plain");

        // Let user choose from WhatsApp, WhatsApp Business, etc.
        Intent chooser = Intent.createChooser(sendIntent, "Share booking via");
        try {
            activity.startActivity(chooser);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(activity, "No app available to share message", Toast.LENGTH_SHORT).show();
        }
    }
    public static void goToHomeActivity(Context context) {
        Intent intent = new Intent(context, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK); // Needed if called from non-Activity
        context.startActivity(intent);
    }

}
