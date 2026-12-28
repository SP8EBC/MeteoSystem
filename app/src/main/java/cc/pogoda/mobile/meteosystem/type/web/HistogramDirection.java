package cc.pogoda.mobile.meteosystem.type.web;

/**
 * Histogram of wind direction. Each bin holds a number of measurements with wind direction
 * within the range given in its description, lower bound inclusive and upper bound exclusive,
 * and an average wind speed of these measurements.
 */
public class HistogramDirection {

    /** How many measurements have been used to create this histogram */
    public int totalRecords;

    /** UTC timestamp in UNIX epoch of the oldest measurement used */
    public long oldestRecordTimestamp;

    /** UTC timestamp in UNIX epoch of the newest measurement used */
    public long newestRecordTimestamp;

    /** N to NNE, 0 - 22.5 degrees */
    public int nToNne;

    /** Average wind speed in m/s of measurements counted in nToNne, zero if the bin is empty */
    public float averageSpeedNToNne;

    /** NNE to NE, 22.5 - 45 degrees */
    public int nneToNe;

    /** Average wind speed in m/s of measurements counted in nneToNe, zero if the bin is empty */
    public float averageSpeedNneToNe;

    /** NE to ENE, 45 - 67.5 degrees */
    public int neToEne;

    /** Average wind speed in m/s of measurements counted in neToEne, zero if the bin is empty */
    public float averageSpeedNeToEne;

    /** ENE to E, 67.5 - 90 degrees */
    public int eneToE;

    /** Average wind speed in m/s of measurements counted in eneToE, zero if the bin is empty */
    public float averageSpeedEneToE;

    /** E to ESE, 90 - 112.5 degrees */
    public int eToEse;

    /** Average wind speed in m/s of measurements counted in eToEse, zero if the bin is empty */
    public float averageSpeedEToEse;

    /** ESE to SE, 112.5 - 135 degrees */
    public int eseToSe;

    /** Average wind speed in m/s of measurements counted in eseToSe, zero if the bin is empty */
    public float averageSpeedEseToSe;

    /** SE to SSE, 135 - 157.5 degrees */
    public int seToSse;

    /** Average wind speed in m/s of measurements counted in seToSse, zero if the bin is empty */
    public float averageSpeedSeToSse;

    /** SSE to S, 157.5 - 180 degrees */
    public int sseToS;

    /** Average wind speed in m/s of measurements counted in sseToS, zero if the bin is empty */
    public float averageSpeedSseToS;

    /** S to SSW, 180 - 202.5 degrees */
    public int sToSsw;

    /** Average wind speed in m/s of measurements counted in sToSsw, zero if the bin is empty */
    public float averageSpeedSToSsw;

    /** SSW to SW, 202.5 - 225 degrees */
    public int sswToSw;

    /** Average wind speed in m/s of measurements counted in sswToSw, zero if the bin is empty */
    public float averageSpeedSswToSw;

    /** SW to WSW, 225 - 247.5 degrees */
    public int swToWsw;

    /** Average wind speed in m/s of measurements counted in swToWsw, zero if the bin is empty */
    public float averageSpeedSwToWsw;

    /** WSW to W, 247.5 - 270 degrees */
    public int wswToW;

    /** Average wind speed in m/s of measurements counted in wswToW, zero if the bin is empty */
    public float averageSpeedWswToW;

    /** W to WNW, 270 - 292.5 degrees */
    public int wToWnw;

    /** Average wind speed in m/s of measurements counted in wToWnw, zero if the bin is empty */
    public float averageSpeedWToWnw;

    /** WNW to NW, 292.5 - 315 degrees */
    public int wnwToNw;

    /** Average wind speed in m/s of measurements counted in wnwToNw, zero if the bin is empty */
    public float averageSpeedWnwToNw;

    /** NW to NNW, 315 - 337.5 degrees */
    public int nwToNnw;

    /** Average wind speed in m/s of measurements counted in nwToNnw, zero if the bin is empty */
    public float averageSpeedNwToNnw;

    /** NNW to N, 337.5 - 360 degrees (360 inclusive) */
    public int nnwToN;

    /** Average wind speed in m/s of measurements counted in nnwToN, zero if the bin is empty */
    public float averageSpeedNnwToN;

    /** Number of measurements in each 22.5 degrees wide sector, starting from north, clockwise */
    public int[] toArray() {
        return new int[] {
                nToNne, nneToNe, neToEne, eneToE,
                eToEse, eseToSe, seToSse, sseToS,
                sToSsw, sswToSw, swToWsw, wswToW,
                wToWnw, wnwToNw, nwToNnw, nnwToN
        };
    }

    /** Average wind speed in m/s in each sector, in the same order as {@link #toArray()} */
    public float[] averageSpeedsToArray() {
        return new float[] {
                averageSpeedNToNne, averageSpeedNneToNe,
                averageSpeedNeToEne, averageSpeedEneToE,
                averageSpeedEToEse, averageSpeedEseToSe,
                averageSpeedSeToSse, averageSpeedSseToS,
                averageSpeedSToSsw, averageSpeedSswToSw,
                averageSpeedSwToWsw, averageSpeedWswToW,
                averageSpeedWToWnw, averageSpeedWnwToNw,
                averageSpeedNwToNnw, averageSpeedNnwToN
        };
    }
}
