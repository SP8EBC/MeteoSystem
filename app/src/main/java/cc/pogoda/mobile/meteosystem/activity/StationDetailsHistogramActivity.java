package cc.pogoda.mobile.meteosystem.activity;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import org.threeten.bp.Instant;
import org.threeten.bp.ZoneId;
import org.threeten.bp.ZonedDateTime;
import org.threeten.bp.format.DateTimeFormatter;
import org.threeten.bp.format.FormatStyle;
import org.tinylog.Logger;

import cc.pogoda.mobile.meteosystem.Main;
import cc.pogoda.mobile.meteosystem.R;
import cc.pogoda.mobile.meteosystem.activity.plot.DirectionHistogramView;
import cc.pogoda.mobile.meteosystem.activity.plot.SpeedColorScaleView;
import cc.pogoda.mobile.meteosystem.activity.plot.SpeedHistogramView;
import cc.pogoda.mobile.meteosystem.dao.HistogramDao;
import cc.pogoda.mobile.meteosystem.type.StationHistograms;
import cc.pogoda.mobile.meteosystem.type.WeatherStation;

public class StationDetailsHistogramActivity  extends ToolbarActivity {

    /**
     * Average wind speed in m/s drawn as the last colour of the wind direction histogram. It is
     * fixed, so colours mean the same for all stations. Higher speeds have the same colour, like
     * the last bin of speed and gusts histograms.
     */
    private static final int DIRECTION_MAX_SPEED = 10;

    Main main = null;

    WeatherStation station = null;

    TextView recordsView = null;

    DirectionHistogramView directionView = null;

    SpeedColorScaleView colorScaleView = null;

    SpeedHistogramView speedView = null;

    SpeedHistogramView gustsView = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_station_details_histogram);

        main = (Main)getApplication();

        station = (WeatherStation) getIntent().getSerializableExtra("station");

        Logger.info("[station.getSystemName() = " + station.getSystemName() +"]");

        TextView title = findViewById(R.id.textViewStationHistogramSummaryTitle);
        title.setText(station.getDisplayedName());

        recordsView = findViewById(R.id.textViewHistogramRecords);
        directionView = findViewById(R.id.directionHistogramView);
        colorScaleView = findViewById(R.id.directionColorScaleView);

        // colour levels are in 0.1 m/s units
        directionView.setColorLevelMax(DIRECTION_MAX_SPEED * 10);
        colorScaleView.setMaxSpeed(DIRECTION_MAX_SPEED);

        speedView = findViewById(R.id.speedHistogramView);
        gustsView = findViewById(R.id.gustsHistogramView);

        gustsView.setBarColor(ContextCompat.getColor(this, R.color.orange_1));

        // the DAO blocks until the web service responds, so it must not be called from the UI thread
        new Thread(() -> {
            StationHistograms histograms = new HistogramDao().getHistogramsForStation(station.getSystemName());

            runOnUiThread(() -> showHistograms(histograms));
        }).start();
    }

    /**
     * @param histograms data to show, or null if the download has failed
     */
    private void showHistograms(@Nullable StationHistograms histograms) {
        // the user might have left this activity before the download finished
        if (isFinishing() || isDestroyed()) {
            return;
        }

        if (histograms == null) {
            recordsView.setText(R.string.no_data);
            Toast.makeText(this, R.string.no_data, Toast.LENGTH_LONG).show();
            return;
        }

        String records = getString(R.string.histogram_records, histograms.direction.totalRecords);
        // there is no time range without any data
        if (histograms.direction.totalRecords > 0) {
            records += "\n" + formatTimeRange(histograms.direction.oldestRecordTimestamp,
                    histograms.direction.newestRecordTimestamp);
        }
        recordsView.setText(records);

        // sectors are coloured by average wind speed, the view takes integers so use 0.1 m/s units
        float[] averageSpeeds = histograms.direction.averageSpeedsToArray();
        int[] colorLevels = new int[averageSpeeds.length];
        for (int i = 0; i < averageSpeeds.length; i++) {
            colorLevels[i] = Math.round(averageSpeeds[i] * 10.0f);
        }

        directionView.setData(histograms.direction.toArray(), colorLevels);
        speedView.setData(histograms.speed.toArray());
        gustsView.setData(histograms.gusts.toArray());
    }

    /**
     * Formats a time range in the time zone of the phone. The date is not repeated if both ends are
     * on the same day.
     *
     * @param from UTC timestamp in UNIX epoch, in seconds
     * @param to UTC timestamp in UNIX epoch, in seconds
     */
    private static String formatTimeRange(long from, long to) {
        ZonedDateTime start = Instant.ofEpochSecond(from).atZone(ZoneId.systemDefault());
        ZonedDateTime end = Instant.ofEpochSecond(to).atZone(ZoneId.systemDefault());

        DateTimeFormatter dateTime = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT);
        DateTimeFormatter time = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT);

        boolean sameDay = start.toLocalDate().equals(end.toLocalDate());

        return start.format(dateTime) + " – " + end.format(sameDay ? time : dateTime);
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
