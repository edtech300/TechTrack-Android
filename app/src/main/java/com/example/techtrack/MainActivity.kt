package com.example.techtrack

import android.content.Context
import android.hardware.*
import android.media.AudioManager
import android.os.Bundle
import android.view.SoundEffectConstants
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.techtrack.ui.theme.TechTrackTheme
import org.json.JSONArray
import java.util.UUID

private val labels = listOf("Device name", "Type", "Manufacturer", "Model", "IPv4 address", "Location", "Status")
private val statuses = listOf("Active", "Spare", "Repair")
private data class Device(val id:String, val fields:List<String>)

class MainActivity : ComponentActivity(), SensorEventListener {
    private var light by mutableStateOf("Light sensor unavailable")
    private val sensors by lazy { getSystemService(SensorManager::class.java) }
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        setContent { TechTrackTheme { Inventory(light) } }
    }
    override fun onResume() {
        super.onResume()
        sensors.getDefaultSensor(Sensor.TYPE_LIGHT)?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }
    override fun onPause() {
        sensors.unregisterListener(this)
        super.onPause()
    }
    override fun onSensorChanged(event:SensorEvent) {
        light = if(event.values[0] < 25) "Low light • Check the device label" else "Light level suitable for reading labels"
    }
    override fun onAccuracyChanged(sensor:Sensor?, accuracy:Int) {}
}

@Composable
private fun Inventory(light:String) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("inventory",Context.MODE_PRIVATE) }
    var devices by remember {
        mutableStateOf(prefs.all.map { (key,value) ->
            val a = JSONArray(value as String)
            Device(key, labels.indices.map { a.getString(it) })
        }.sortedBy { it.fields.first().lowercase() })
    }
    var editor by remember { mutableStateOf<Device?>(null) }
    var removal by remember { mutableStateOf<Device?>(null) }
    var query by remember { mutableStateOf("") }
    val active = devices.count { it.fields.last()=="Active" }
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    val visible = devices.filter { d -> d.fields.any { it.contains(query.trim(),true) } }
    Scaffold { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(18.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Image(painterResource(android.R.drawable.ic_menu_agenda),"Inventory",Modifier.size(36.dp))
                Text("TechTrack",style=MaterialTheme.typography.headlineLarge)
            }
            Text("$active active / ${devices.size} devices")
            Canvas(Modifier.fillMaxWidth().height(8.dp)) {
                drawRect(track)
                drawRect(color,size=size.copy(width=size.width*active/devices.size.coerceAtLeast(1)))
            }
            OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Search inventory")},singleLine=true)
            Button({ editor=Device("",List(6){""}+"Active") }, Modifier.fillMaxWidth()) { Text("Add device") }
            if(visible.isEmpty()) Text(if(devices.isEmpty()) "Add your first device to start." else "No matching devices.")
            LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                items(visible,key={it.id}) { d ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(d.fields[0],style=MaterialTheme.typography.titleLarge)
                            for(i in 1..6) if(d.fields[i].isNotBlank()) Text(labels[i]+" • "+d.fields[i])
                            Row {
                                TextButton({editor=d}) { Text("Edit") }
                                TextButton({removal=d}) { Text("Delete",color=MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }
    editor?.let { d ->
        val fields=remember(d){ d.fields.toMutableStateList() }
        val invalid = !validAddress(fields[4].trim())
        AlertDialog(onDismissRequest={editor=null},title={Text(if(d.id.isEmpty()) "Add device" else "Edit device")},
            text={
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(light,style=MaterialTheme.typography.bodySmall)
                    for(i in 0..5) {
                        OutlinedTextField(fields[i],{value -> fields[i]=value.take(100)},label={Text(labels[i]+if(i==0) " (required)" else "")},
                            singleLine=true,isError=i==4 && invalid)
                        if(i==4 && invalid) Text("Use four numbers from 0 to 255.",color=MaterialTheme.colorScheme.error)
                    }
                    Text("Status")
                    statuses.forEach { s ->
                        Row(Modifier.fillMaxWidth().clickable { fields[6]=s }.padding(vertical=10.dp),
                            verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                            RadioButton(fields[6]==s,null)
                            Text("  "+s)
                        }
                    }
                }
            },dismissButton={TextButton({editor=null}){Text("Cancel")}},
            confirmButton={TextButton(enabled=fields[0].isNotBlank() && !invalid,onClick={
                val updated=Device(d.id.ifEmpty { UUID.randomUUID().toString() },fields.map { it.trim() })
                prefs.edit().putString(updated.id,JSONArray(updated.fields).toString()).apply()
                devices=(devices.filterNot { it.id==updated.id }+updated).sortedBy { it.fields[0].lowercase() }
                query=""
                editor=null
                context.getSystemService(AudioManager::class.java).playSoundEffect(SoundEffectConstants.CLICK)
                Toast.makeText(context,"Device saved",Toast.LENGTH_SHORT).show()
            }) { Text("Save device") }})
    }
    removal?.let { d ->
        AlertDialog(onDismissRequest={removal=null},title={Text("Delete "+d.fields.first()+"?")},
            text={Text("This will remove the record from this phone.")},
            dismissButton={TextButton({removal=null}){Text("Cancel")}},
            confirmButton={TextButton({
                prefs.edit().remove(d.id).apply()
                devices=devices.filterNot { it.id==d.id }
                removal=null
            }){Text("Delete")}})
    }
}
