package com.gathin.tvhome;

import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/**
 * Local patch (header_weather): one line under the clock, "-3°C  ·  Light snow  ·  Feels -8°", from Open-Meteo
 * (no account or key) for config.xml's latitude and longitude. Read at most every 30 minutes while Home is shown,
 * 5 minutes after a failure. The only thing sent is the two coordinates.
 */
final class Weather {
    private static String text = "";
    private static long tried;
    private static boolean busy;

    private Weather() {}

    static void into(TextView view, String latitude, String longitude) {
        if (latitude.isEmpty() || longitude.isEmpty()) return;
        view.setVisibility(View.VISIBLE);
        view.setText(text);
        long now = SystemClock.elapsedRealtime();
        if (busy || (tried != 0 && now - tried < (text.isEmpty() ? 5 : 30) * 60_000L)) return;
        busy = true;
        tried = now;
        new Thread(() -> {
            String line = fetch(latitude, longitude);
            view.post(() -> {
                busy = false;
                if (line != null) {
                    text = line;
                    view.setText(line);
                }
            });
        }, "weather").start();
    }

    private static String fetch(String latitude, String longitude) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL("https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                    + "&longitude=" + longitude
                    + "&current=temperature_2m,apparent_temperature,weather_code&timezone=auto").openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            if (c.getResponseCode() != 200) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = c.getInputStream()) {
                byte[] buf = new byte[4096];
                for (int n; (n = in.read(buf)) > 0 && out.size() < 65536; ) out.write(buf, 0, n);
            }
            JSONObject now = new JSONObject(out.toString("UTF-8")).getJSONObject("current");
            long temp = Math.round(now.getDouble("temperature_2m"));
            long feels = Math.round(now.getDouble("apparent_temperature"));
            return String.format(Locale.ROOT, "%d°C  ·  %s  ·  Feels %d°", temp, words(now.getInt("weather_code")), feels);
        } catch (Exception e) {
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /** WMO weather interpretation codes, as Open-Meteo reports them. */
    private static String words(int code) {
        switch (code) {
            case 0: return "Clear";
            case 1: return "Mostly clear";
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45: case 48: return "Fog";
            case 51: case 53: case 55: return "Drizzle";
            case 56: case 57: return "Freezing drizzle";
            case 61: return "Light rain";
            case 63: return "Rain";
            case 65: return "Heavy rain";
            case 66: case 67: return "Freezing rain";
            case 71: return "Light snow";
            case 73: return "Snow";
            case 75: return "Heavy snow";
            case 77: return "Snow grains";
            case 80: case 81: case 82: return "Showers";
            case 85: case 86: return "Snow showers";
            case 95: case 96: case 99: return "Thunderstorm";
            default: return "";
        }
    }
}
