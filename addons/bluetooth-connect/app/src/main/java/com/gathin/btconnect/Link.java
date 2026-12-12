package com.gathin.btconnect;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;

/**
 * Connecting and disconnecting a paired speaker. Android's public API has neither, so this calls the audio
 * profile's own connect and disconnect, which a plain app may use with the Nearby devices permission
 * (BLUETOOTH_ADMIN up to Android 11).
 */
final class Link {
    private Link() { }

    /** A speaker or headphones: anything the TV can send sound to. */
    static boolean isAudio(BluetoothClass c) {
        if (c == null) return true;   // unknown class: show it rather than hide a speaker
        return c.getMajorDeviceClass() == BluetoothClass.Device.Major.AUDIO_VIDEO
                || c.hasService(BluetoothClass.Service.AUDIO);
    }

    /**
     * sbc_only: moves a connected speaker from an optional codec to SBC, and asks Android to keep it there. None of
     * this is public API, so each step is tried on its own and a refusal is only logged.
     */
    static void preferSbc(BluetoothA2dp a2dp, BluetoothDevice device) {
        String tag = "BtConnect";
        try {
            Object status = BluetoothA2dp.class.getMethod("getCodecStatus", BluetoothDevice.class).invoke(a2dp, device);
            Object config = status == null ? null : status.getClass().getMethod("getCodecConfig").invoke(status);
            Object type = config == null ? null : config.getClass().getMethod("getCodecType").invoke(config);
            android.util.Log.i(tag, "codec type before: " + type);
            if (Integer.valueOf(0).equals(type)) return;  // SOURCE_CODEC_TYPE_SBC
        } catch (ReflectiveOperationException | RuntimeException unknown) {
            android.util.Log.w(tag, "codec status unavailable: " + unknown);
        }
        try {
            BluetoothA2dp.class.getMethod("disableOptionalCodecs", BluetoothDevice.class).invoke(a2dp, device);
            android.util.Log.i(tag, "optional codecs off for this connection");
        } catch (ReflectiveOperationException | RuntimeException refused) {
            android.util.Log.w(tag, "disableOptionalCodecs refused: " + refused + " / " + refused.getCause());
        }
        try {
            // A third way, for firmware that refuses the two above: name SBC as the codec to use.
            Class<?> config = Class.forName("android.bluetooth.BluetoothCodecConfig");
            Object sbc = config.getConstructor(int.class, int.class, int.class, int.class, int.class,
                    long.class, long.class, long.class, long.class)
                    .newInstance(0, 1000 * 1000, 0, 0, 0, 0L, 0L, 0L, 0L);  // SBC, highest priority, the rest as-is
            BluetoothA2dp.class.getMethod("setCodecConfigPreference", BluetoothDevice.class, config)
                    .invoke(a2dp, device, sbc);
            android.util.Log.i(tag, "asked for SBC by preference");
        } catch (ReflectiveOperationException | RuntimeException refused) {
            android.util.Log.w(tag, "setCodecConfigPreference refused: " + refused + " / " + refused.getCause());
        }
        try {
            BluetoothA2dp.class.getMethod("setOptionalCodecsEnabled", BluetoothDevice.class, int.class)
                    .invoke(a2dp, device, 0);
            android.util.Log.i(tag, "optional codecs off for later connections");
        } catch (ReflectiveOperationException | RuntimeException refused) {
            android.util.Log.w(tag, "setOptionalCodecsEnabled refused: " + refused + " / " + refused.getCause());
        }
    }

    /** True when Android accepted the request; the connection itself changes a moment later. */
    static boolean set(BluetoothA2dp a2dp, BluetoothDevice device, boolean connect) {
        try {
            return (Boolean) BluetoothA2dp.class.getMethod(connect ? "connect" : "disconnect", BluetoothDevice.class)
                    .invoke(a2dp, device);
        } catch (ReflectiveOperationException | SecurityException refused) {
            return false;
        }
    }
}
