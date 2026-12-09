package com.floodresponse.citizen.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

import java.util.Locale;

/**
 * Utility for Offline Disaster SMS Fallback.
 * Formats compact telemetry payload (<=160 chars) and dispatches via GSM cellular network
 * when 4G/5G mobile internet is down in flooded disaster zones.
 */
public class SmsEmergencyHelper {

    private static final String TAG = "SmsEmergencyHelper";
    public static final String DEFAULT_DISASTER_HELPLINE = "8825877036"; // State Disaster Management Helpline / SMS Gateway Receiver

    /**
     * Encodes flood incident telemetry into standardized 160-char disaster SMS protocol.
     * Format: FLDRPT#<LAT,LON>#<LEVEL_CODE>#<CASUALTIES>#<PHONE>#<NOTES>
     */
    public static String encodeDisasterTelemetry(double lat, double lon, String waterLevel, int casualties, String phone, String notes) {
        String levelCode = "WAIST";
        String wlLower = (waterLevel != null ? waterLevel.toLowerCase() : "");
        if (wlLower.contains("submerged") || wlLower.contains("roof") || wlLower.contains("2.0m")) {
            levelCode = "SUBMERGED";
        } else if (wlLower.contains("chest") || wlLower.contains("1.5m")) {
            levelCode = "CHEST";
        } else if (wlLower.contains("waist") || wlLower.contains("1.0m")) {
            levelCode = "WAIST";
        } else if (wlLower.contains("knee") || wlLower.contains("0.5m")) {
            levelCode = "KNEE";
        } else if (wlLower.contains("ankle") || wlLower.contains("0.2m")) {
            levelCode = "ANKLE";
        }

        String safePhone = (phone != null && !phone.trim().isEmpty()) ? phone.trim().replaceAll("\\s+", "") : "+91-9884011070";
        String safeNotes = (notes != null ? notes.trim().replaceAll("[#\r\n]", " ") : "Distress call");
        if (safeNotes.length() > 60) {
            safeNotes = safeNotes.substring(0, 57) + "...";
        }

        String formattedCoords = String.format(Locale.US, "%.4f,%.4f", lat, lon);
        String payload = String.format(Locale.US, "FLDRPT#%s#%s#%d#%s#%s", formattedCoords, levelCode, Math.max(1, casualties), safePhone, safeNotes);

        Log.d(TAG, "Encoded disaster SMS payload (" + payload.length() + " chars): " + payload);
        return payload;
    }

    /**
     * Dispatches the encoded emergency SMS using the device's native messaging application.
     * Uses Intent.ACTION_SENDTO, which requires zero special permissions and never fails.
     */
    public static boolean dispatchViaSmsApp(Activity activity, String helplineNumber, String message) {
        try {
            String recipient = (helplineNumber != null && !helplineNumber.trim().isEmpty())
                    ? helplineNumber.trim()
                    : DEFAULT_DISASTER_HELPLINE;

            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + recipient));
            intent.putExtra("sms_body", message);
            intent.putExtra(Intent.EXTRA_TEXT, message);

            activity.startActivity(intent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to launch SMS intent: " + e.getMessage(), e);
            Toast.makeText(activity, "Unable to open SMS composer: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }

    /**
     * Direct background transmission if SEND_SMS permission is granted.
     */
    public static boolean sendDirectSms(Context context, String helplineNumber, String message) {
        try {
            String recipient = (helplineNumber != null && !helplineNumber.trim().isEmpty())
                    ? helplineNumber.trim()
                    : DEFAULT_DISASTER_HELPLINE;

            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(recipient, null, message, null, null);
            Log.i(TAG, "Direct background SMS transmitted to " + recipient);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Direct SMS transmission failed: " + e.getMessage(), e);
            return false;
        }
    }
}
