package fr.reivaxy.kinetix;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import java.nio.charset.StandardCharsets;
import java.util.Locale;


public class HandHandler {
    private final String TAG = HandHandler.class.getSimpleName();

    private static HandHandler instance = null;
    private static FirstFragment fragment = null;
    private static VoiceStatusUI voiceStatusUI = null;
    private CustomSTT cstt;
    // MODIFICADO (aula, español): el análisis de la frase está ahora en VoiceCommandParser,
    // que entiende "posición"/"position", palabras con tilde o ñ, y órdenes de dos palabras.

    private String lastPosition = "";

    private HandHandler(@NonNull FirstFragment fragment, @NonNull VoiceStatusUI voiceStatusUI) {
        this.fragment = fragment;
        this.voiceStatusUI = voiceStatusUI;
        cstt = new CustomSTT(fragment.getActivity(), Locale.getDefault(), this);
    }

    public static HandHandler getInstance(@NonNull FirstFragment fragment, @NonNull VoiceStatusUI voiceStatusUI) {
        if (instance == null) {
            instance = new HandHandler(fragment, voiceStatusUI);
        }
        return instance;
    }
    public static HandHandler getInstance() throws Exception {
        if (instance == null) {
            throw new Exception("HandHandler not initialized");
        }
        return instance;
    }

    public VoiceStatusUI getVoiceStatusUI() {
        return voiceStatusUI;
    }

    public void connect() {
        connect(null);
    }
    public void connect(String macAddress) {

        Context context = fragment.getContext();
        SharedPreferences sharedPreferences =
                PreferenceManager.getDefaultSharedPreferences(context);
        if (macAddress != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(context.getString(R.string.macAddressKey), macAddress);
            editor.apply();
        } else {
            macAddress = sharedPreferences.getString(context.getString(R.string.macAddressKey), "");
        }

        if (macAddress.isEmpty()) {
            fragment.emptyAddress();
            return;
        }
        boolean connected = BluetoothHandler.getInstance().connect(context, macAddress);
        if (connected) {
            fragment.showConnecting();
        }
    }

    public void gotVocalMessage(String message) {
        if (VoiceCommandParser.isConnectRequest(message)) {
            connect();
            return;
        }
        VoiceCommandParser.Result result = VoiceCommandParser.parse(message);
        if (result == null) {
            Log.i(TAG, String.format("No pattern found in: '%s'", message));
            return;
        }
        Log.i(TAG, String.format("Position found: '%s'", result.words));
        voiceStatusUI.setResult(result.words);

        String translated = result.command;
        Log.i(TAG, String.format("Translated '%s' to '%s'", message, translated));
        if (translated == null) {
            return;
        }

        if(translated.equalsIgnoreCase("calibration")) {
            return;
        }
        fragment.flashButton(translated);
        setPosition(translated);
    }

    public void setPosition(String position) {
        // Sometimes one voice command can lead to several strings and will then send duplcated commands.
        // For instance: "position four" will trigger at least twice recognition events:
        // "position 4" and "position four" and both will result in sending twice "four"
        if (!position.equals("come") && position.equals(lastPosition)) {
            Log.d(TAG, "setPosition: skipping same position " + position);
            return;
        }
        Log.e(TAG, String.format("setPosition: %s", position));
        if (BluetoothHandler.getInstance().isConnected()) {
            lastPosition = position;
            BluetoothHandler.getInstance().writeCustomCharacteristic(position.getBytes(StandardCharsets.UTF_8));
        } else {
            Log.e(TAG, "setPosition: not connected");
            fragment.showConnected(false);
        }
    }

    public void stop() {
        if (cstt != null) {
            cstt.stopCustomSTT();
        }
        new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(200);
                } catch ( InterruptedException e ) {
                }
                voiceStatusUI.clear();
            }
        }).start();
    }
    public void start() {
        if (cstt != null) {
            cstt.startCustomSTT();
        }
    }
}
