package com.sandro.lightsensor

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.Color
import android.graphics.drawable.Icon
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null
    private var lightQuantity = mutableFloatStateOf(0f)

    private var listener: SensorEventListener? = null

    private var snapshotValue = mutableFloatStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        listener = object : SensorEventListener{
            override  fun onSensorChanged(event: SensorEvent){
                lightQuantity.floatValue = event.values[0]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener,lightSensor, SensorManager.SENSOR_DELAY_NORMAL)

        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Greeting(
                    lightValue = lightQuantity.floatValue,
                    snapshotValue = snapshotValue.floatValue,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
    override fun onPause(){
        super.onPause()
        sensorManager.unregisterListener(listener)
    }

    override fun onResume(){
        super.onResume()
        listener?.let{
            sensorManager.registerListener(it,lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean{
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN){
            snapshotValue.floatValue = lightQuantity.floatValue
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}

@Composable
fun Greeting(lightValue: Float, snapshotValue: Float, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Text(
            text = "${lightValue.toInt()} ",
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "lux",
            fontSize = 24.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Snapshot",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Text(
            text = "${snapshotValue.toInt()} lux",
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GreetingPreview() {
    Greeting(0f,0f)
}