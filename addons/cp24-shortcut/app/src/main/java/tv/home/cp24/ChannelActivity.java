package tv.home.cp24;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/**
 * One press to CP24: asks the Fibe TV app to play the channel through its own TV link,
 * fonsetv://watchOnDevice/channel/<call sign>. The app looks the call sign up in its channel list;
 * a channel number is not accepted there. Without that link the Fibe TV app is opened normally.
 */
public final class ChannelActivity extends Activity {
    private static final String FIBE = "com.quickplay.android.bellmediaplayer";
    private static final String CALL_SIGN = "CP24H";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent channel = new Intent(Intent.ACTION_VIEW, Uri.parse("fonsetv://watchOnDevice/channel/" + CALL_SIGN))
                .setPackage(FIBE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(channel);
        } catch (RuntimeException noLink) {
            Intent app = getPackageManager().getLeanbackLaunchIntentForPackage(FIBE);
            if (app != null) startActivity(app);
            else Toast.makeText(this, R.string.missing, Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
