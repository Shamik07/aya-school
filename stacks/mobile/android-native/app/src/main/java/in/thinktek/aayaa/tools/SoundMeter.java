package in.thinktek.aayaa.tools;

// AIDEV-NOTE: Safe zero-permission no-op replacing legacy /dev/null MediaRecorder for Play Families compliance.
public class SoundMeter {
    public static final String TAG = SoundMeter.class.getSimpleName();

    public void start() {
    }

    public void stop() {
    }

    public double getAmplitude() {
        return 0.0;
    }

    public double getAmplitudeEMA() {
        return 0.0;
    }
}
