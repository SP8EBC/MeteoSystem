package cc.pogoda.mobile.meteosystem.type;

import cc.pogoda.mobile.meteosystem.type.web.HistogramDirection;
import cc.pogoda.mobile.meteosystem.type.web.HistogramSpeed;

/**
 * Complete set of wind histograms for a single station.
 */
public class StationHistograms {

    public final HistogramDirection direction;

    public final HistogramSpeed speed;

    public final HistogramSpeed gusts;

    public StationHistograms(HistogramDirection direction, HistogramSpeed speed, HistogramSpeed gusts) {
        this.direction = direction;
        this.speed = speed;
        this.gusts = gusts;
    }
}
