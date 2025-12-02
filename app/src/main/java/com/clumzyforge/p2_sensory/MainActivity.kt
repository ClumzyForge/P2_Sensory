package com.clumzyforge.p2_sensory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.TriggerEvent
import android.hardware.TriggerEventListener
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.clumzyforge.p2_sensory.ui.theme.P2_SensoryTheme
import kotlin.math.ln


private lateinit var sensorManager : SensorManager

private var accelerometer : Sensor? = null
private var light : Sensor? = null

var zmienna = 0f

class MainActivity : ComponentActivity(), SensorEventListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        //val deviceSensors : List<Sensor> = sensorManager.getSensorList(Sensor.TYPE_ALL)

        accelerometer = if(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null) {
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        } else { null }

        light = if(sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) != null) {
            sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        } else { null }

        val triggerEventListener = object : TriggerEventListener() {
            override fun onTrigger(event: TriggerEvent?) {
                if(event != null) {
                    zmienna = event.values[0]
                } else zmienna = -1f
            }
        }

        //accelerometer?.also { sensor -> sensorManager.requestTriggerSensor(triggerEventListener, sensor) }

        sensorManager.registerListener(this,  accelerometer, SensorManager.SENSOR_DELAY_NORMAL)

        enableEdgeToEdge()
        setContent {
            P2_SensoryTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = true,
                                onClick = { navController.navigate(Screens.acc.toString()) },
                                label = { Text("Acc") },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Build,
                                        contentDescription = "icon"
                                    )
                                }
                            )
                            NavigationBarItem(
                                selected = true,
                                onClick = { navController.navigate(Screens.light.toString()) },
                                label = { Text("Light") },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Build,
                                        contentDescription = "icon"
                                    )
                                }
                            )
                            NavigationBarItem(
                                selected = true,
                                onClick = { navController.navigate(Screens.grav.toString()) },
                                label = { Text("Grav") },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Build,
                                        contentDescription = "icon"
                                    )
                                }
                            )
                        }
                    }

                ) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                    //Accelerometer()

                    NavHost(navController = navController, startDestination = Screens.acc.toString()) {
                        composable(route = Screens.acc.toString()) {
                            Accelerometer()
                        }
                        composable(route = Screens.light.toString()) {
                            LightSensor()
                        }
                        composable(route = Screens.grav.toString()) {
                            GravitySensor()
                        }
                    }
                }
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if(event != null) {
            zmienna = event.values[0]
        } else zmienna = -1f
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        //TODO("Not yet implemented")
    }
}

enum class Screens {
    acc,
    light,
    grav
}

@Composable
fun rememberSensorState(sensorType: Int): State<List<Float>> {
    val context = LocalContext.current
    val sensorData = remember { mutableStateOf(emptyList<Float>()) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(sensorType)

        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) { sensorData.value = event.values.toList() }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {  }
        }

        sensor?.let { sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        onDispose { sensorManager.unregisterListener(sensorListener) }
    }

    return sensorData
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    return
    val rvalue by rememberSensorState(Sensor.TYPE_ACCELEROMETER)
    val light by rememberSensorState(Sensor.TYPE_LIGHT)
    val data = rvalue.getOrNull(0) ?: 0f
    val data2 = light.getOrNull(0) ?: 0f

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Sensor: ${accelerometer?.name}!")
        Text("Value: ${data}")
        Text("Value: ${light}")
    }
}

@Composable
fun Accelerometer() {
    val data by rememberSensorState(Sensor.TYPE_ACCELEROMETER)
    var x = data.getOrNull(0) ?: 0f
    var y = data.getOrNull(1) ?: 0f
    var z = data.getOrNull(2) ?: 0f

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().background(Color.Cyan)
    ) {
        DrawImage(x)
        DrawImage(y)
        DrawImage(z)
        Text("Akcelerometr")
        Text("X: ${x}, Y: ${y}, Z: ${z}")
    }
}

@Composable
fun DrawImage(value: Float) {
    var xMod = Modifier.width(50.dp * ln(2.0).toFloat()).height(50.dp * ln(2.0).toFloat())

    var tempModifier = xMod
    if(value > 2) {
        tempModifier = Modifier.width(50.dp * ln(value.toDouble()).toFloat()).height(50.dp * ln( value.toDouble() ).toFloat())
    }
    Image(
        painter = painterResource(id = R.drawable.ic_launcher_foreground),
        contentDescription = "Image",
        modifier = tempModifier
    )
}

@Composable
fun LightSensor() {
    val data by rememberSensorState(Sensor.TYPE_LIGHT)
    var light = data.getOrNull(0) ?: 0f

    var BackColor = Color.White
    var TextColor = Color.Black

    if(light > 200) {
        BackColor = Color.White
        TextColor = Color.Black
    } else {
        BackColor = Color.Black
        TextColor = Color.White
    }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().background(BackColor)
    ) {
        Text(
            text = "Czujnik światła",
            color = TextColor
        )
        Text(
            text = "Value: ${light}",
            color = TextColor
        )
    }
}

@Composable
fun GravitySensor() {
    val data by rememberSensorState(Sensor.TYPE_GRAVITY)
    var x = data.getOrNull(0) ?: 0f
    var y = data.getOrNull(1) ?: 0f
    var z = data.getOrNull(2) ?: 0f

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Żyroskop")
        Text("X: ${x}, Y: ${y}, Z: ${z}")
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    P2_SensoryTheme {
        //Greeting("Android")
    }
}