package cc.pogoda.mobile.meteosystem.dao;

import org.tinylog.Logger;

import java.io.IOException;

import cc.pogoda.mobile.meteosystem.type.StationHistograms;
import cc.pogoda.mobile.meteosystem.type.web.HistogramDirection;
import cc.pogoda.mobile.meteosystem.type.web.HistogramSpeed;
import cc.pogoda.mobile.meteosystem.web.HistogramConsumer;
import cc.pogoda.mobile.meteosystem.web.RestClientConfig;
import retrofit2.Response;

public class HistogramDao {

    Response<HistogramDirection> histogramDirection = null;

    Response <HistogramSpeed> windSpeedDirection = null;

    Response <HistogramSpeed> windgustsDirection = null;

    String stationName;

    class Worker implements Runnable {

        @Override
        public void run() {
            RestClientConfig client = new RestClientConfig();

            HistogramConsumer consumer = client.getWeatherStationClient().create(HistogramConsumer.class);

            try {
                histogramDirection = consumer.getDirectionHistogramForStation(stationName, (long)0, (long)0).execute();
                windSpeedDirection = consumer.getSpeedHistogramForStation(stationName, (long)0, (long)0).execute();
                windgustsDirection = consumer.getGustsHistogramForStation(stationName, (long)0, (long)0).execute();
            } catch (IOException e) {
                Logger.error("[station = " + stationName + "][IOException][e = " + e.getLocalizedMessage() + "]");
                e.printStackTrace();
            } catch (RuntimeException e) {
                Logger.error("[station = " + stationName + "][RuntimeException][e = " + e.getLocalizedMessage() + "]");
                e.printStackTrace();
            }
        }
    }

    /**
     * Downloads all wind histograms for given station. Blocks until the web service responds.
     *
     * @return complete set of histograms, or null if any of them could not be downloaded
     */
    public StationHistograms getHistogramsForStation(String name) {

        this.stationName = name;

        // do not mix in responses from a previous call if this one fails
        histogramDirection = null;
        windSpeedDirection = null;
        windgustsDirection = null;

        Thread worker = new Thread(new Worker());

        worker.start();

        try {
            // wait for the web service responses
            worker.join();
        } catch (InterruptedException e) {
            Logger.error("[station = " + name + "][InterruptedException]");
            e.printStackTrace();

            return null;
        }

        // requests are done one after another, so a missing response means that something has failed
        if (histogramDirection == null || windSpeedDirection == null || windgustsDirection == null) {
            Logger.error("[station = " + name + "][at least one response is null]");

            return null;
        }

        HistogramDirection direction = histogramDirection.body();
        HistogramSpeed speed = windSpeedDirection.body();
        HistogramSpeed gusts = windgustsDirection.body();

        // body is null in case of HTTP error
        if (direction == null || speed == null || gusts == null) {
            Logger.error("[station = " + name + "][direction code = " + histogramDirection.code() +
                    "][speed code = " + windSpeedDirection.code() +
                    "][gusts code = " + windgustsDirection.code() + "][at least one response body is null]");

            return null;
        }

        return new StationHistograms(direction, speed, gusts);
    }
}
