package in.thinktek.aayaa.tools.flip;

/**
 * Created by Shamik on 02-09-2016.
 */

public class OverFlipperFactory {

    static OverFlipper create(FlipView v, OverFlipMode mode) {
        switch(mode) {
            case GLOW:
                return new GlowOverFlipper(v);
            case RUBBER_BAND:
                return new RubberBandOverFlipper();
        }
        return null;
    }

}
