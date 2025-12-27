package com.example.lab6task1;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity
        implements SensorEventListener {

    SensorManager sensorManager;
    List<Sensor> sensorList;
    Sensor selectedSensor;

    ListView sensorListView;
    TextView sensorDataValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sensorListView = findViewById(R.id.sensorListView);
        sensorDataValue = findViewById(R.id.sensorDataValue);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        sensorList = sensorManager.getSensorList(Sensor.TYPE_ALL);

        ArrayList<String> sensorNames = new ArrayList<>();
        for (Sensor sensor : sensorList) {
            sensorNames.add(sensor.getName() + " (" + sensor.getVendor() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                sensorNames
        );

        sensorListView.setAdapter(adapter);

        sensorListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedSensor = sensorList.get(position);
            sensorDataValue.setText("Listening to " + selectedSensor.getName());
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (selectedSensor != null) {
            sensorManager.registerListener(
                    this,
                    selectedSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
            );
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (selectedSensor == null) return;

        if (event.sensor.getType() == selectedSensor.getType()) {

            StringBuilder data = new StringBuilder();

            for (int i = 0; i < event.values.length; i++) {
                data.append("Value ")
                        .append(i)
                        .append(": ")
                        .append(event.values[i])
                        .append("\n");
            }

            sensorDataValue.setText(data.toString());
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }
}
