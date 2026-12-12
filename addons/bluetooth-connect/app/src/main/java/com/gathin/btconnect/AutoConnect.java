package com.gathin.btconnect;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/**
 * Local patch: keeps one paired speaker as the default. When the TV starts, and whenever the launcher asks
 * (com.gathin.btconnect.AUTO_CONNECT, sent as Home comes to the front), the speaker named in
 * R.string.preferred_speaker is connected if it is paired and not connected already. A speaker that is switched
 * off just stays disconnected until the next try. Nothing else is disconnected.
 *
 * With R.bool.sbc_only, every connected speaker that is on an optional codec (AAC, aptX, LDAC) is moved to SBC at
 * the same moments: over AAC the sound ran about a quarter of a second behind the picture on a speaker that
 * reports no delay, and SBC has the shortest path.
 */
public final class AutoConnect extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String want = context.getString(R.string.preferred_speaker).trim();
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        // sbc_only: also look at the speakers that are connected already, whichever they are.
        final boolean sbcOnly = context.getResources().getBoolean(R.bool.sbc_only);
        if ((want.isEmpty() && !sbcOnly) || adapter == null) return;
        BluetoothDevice found = null;
        try {
            if (!adapter.isEnabled()) return;
            for (BluetoothDevice device : adapter.getBondedDevices()) {
                String alias = Build.VERSION.SDK_INT >= 30 ? device.getAlias() : null;
                if (!want.isEmpty() && (want.equalsIgnoreCase(device.getName()) || want.equalsIgnoreCase(alias))) {
                    found = device;
                    break;
                }
            }
        } catch (SecurityException noPermission) {
            return;
        }
        if (found == null && !sbcOnly) return;
        final BluetoothDevice target = found;
        final PendingResult pending = goAsync();
        boolean asked = adapter.getProfileProxy(context.getApplicationContext(), new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int profile, BluetoothProfile proxy) {
                try {
                    BluetoothA2dp a2dp = (BluetoothA2dp) proxy;
                    if (target != null && a2dp.getConnectionState(target) == BluetoothProfile.STATE_DISCONNECTED) {
                        Link.set(a2dp, target, true);
                    }
                    if (sbcOnly) for (BluetoothDevice device : a2dp.getConnectedDevices()) Link.preferSbc(a2dp, device);
                } catch (SecurityException noPermission) {
                    // Nearby devices was not granted: nothing to do.
                } finally {
                    adapter.closeProfileProxy(BluetoothProfile.A2DP, proxy);
                    pending.finish();
                }
            }

            @Override
            public void onServiceDisconnected(int profile) { }
        }, BluetoothProfile.A2DP);
        if (!asked) pending.finish();
    }
}
