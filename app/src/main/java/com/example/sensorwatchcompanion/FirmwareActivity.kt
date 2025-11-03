package com.example.sensorwatchcompanion

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.st.st25sdk.NFCTag
import com.st.st25sdk.STException
import com.st.st25sdk.ftmprotocol.FtmCommands
import com.st.st25sdk.ftmprotocol.FtmProtocol
import com.st.st25sdk.type5.st25dv.ST25DVTag
import com.st.st25sdk.Crc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FirmwareActivity : ComponentActivity() {

    private var nfcAdapter: NfcAdapter? = null
    private var currentNfcTag by  mutableStateOf<NFCTag?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        enableEdgeToEdge()
        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                NfcFirmwarePage(
                    modifier = Modifier.padding(innerPadding),
                    nfcAvailable = nfcAdapter != null,
                    tagName = try { currentNfcTag?.name } catch (_: Exception) { null },
                    uid = try { currentNfcTag?.uidString } catch (_: Exception) { null },
                    onPickAndUploadUf2 = { uri, onProgress, onCompleted, onError, onLog, onActivity ->
                        lifecycleScope.launch(Dispatchers.IO) { uploadFirmwareViaFtm(uri, onProgress, onCompleted, onError, onLog, onActivity) }
                    },
                    onPickAndUploadBinary = { uri, onProgress, onCompleted, onError, onLog, onActivity ->
                        lifecycleScope.launch(Dispatchers.IO) { uploadFirmwareViaFtmBinary(uri, onProgress, onCompleted, onError, onLog, onActivity) }
                    },
                    onSendTest = { onLog, onActivity, onCompleted, onError ->
                        lifecycleScope.launch(Dispatchers.IO) { sendTestFtmCommand(onLog, onActivity, onCompleted, onError) }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.let { adapter ->
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_MUTABLE
            )
            val filters: Array<IntentFilter>? = null
            val techLists: Array<Array<String>>? = null
            adapter.enableForegroundDispatch(this, pendingIntent, filters, techLists)
        }

        handleIntent(intent)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action == NfcAdapter.ACTION_NDEF_DISCOVERED ||
            action == NfcAdapter.ACTION_TECH_DISCOVERED ||
            action == NfcAdapter.ACTION_TAG_DISCOVERED
        ) {
            val androidTag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
            if (androidTag != null) {
                lifecycleScope.launch {
                    val result = TagDiscovery().performTagDiscovery(androidTag)
                    currentNfcTag = when (result) {
                        is TagDiscovery.DiscoveryResult.Success -> {
                            result.tagInfo.nfcTag
                        }
                        else -> {
                            null
                        }
                    }
                }
            }
        }
    }

    private suspend fun uploadFirmwareViaFtm(
        uri: Uri?,
        onProgress: (phase: String, transmitted: Int, acknowledged: Int, total: Int) -> Unit,
        onCompleted: () -> Unit,
        onError: (Throwable?) -> Unit,
        onLog: (String) -> Unit,
        onActivity: (String) -> Unit
    ) {
        val nfcTag = currentNfcTag as? ST25DVTag ?: return
        if (uri == null) return

        val content = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return
        runOnUiThread { onLog("Firmware file content (first 512 bytes): " + content.toHexString(maxBytesToShow = 512)) }

        val ftm = FtmCommands(nfcTag)
        ftm.setMinTimeInMsBetweenSendCmds(20);
        ftm.setMinTimeInMsWhenWaitingAck(20);
        ftm.setSegmentLength(1);
        try {
            // Send the firmware file
            onProgress("Uploading firmware", 0, 0, content.size)
            runOnUiThread {
                onActivity("Sending firmware (${content.size} bytes)")
                onLog("CMD 0x" + FtmCommands.FTM_CMD_FW_UPGRADE.toHex() + " -> <" + content.size + " bytes>")
            }

//            ftm.setFastCommandUsage(true)
            val fwResponse: Any? = ftm.sendCmdAndWaitForCompletion(
                /*cmdId=*/FtmCommands.FTM_CMD_FW_UPGRADE,
                /*data=*/content,
                /*isErrorControlNeeded=*/false,
                /*isResponseExpected=*/true,
                /*transferProgressionListener=*/object : FtmProtocol.TransferProgressionListener {
                    override fun transmissionProgress(transmittedBytes: Int, acknowledgedBytes: Int, totalSize: Int) {
                        runOnUiThread {
                            onProgress("Uploading firmware", transmittedBytes, acknowledgedBytes, totalSize)
                            onActivity("Transmitting firmware (${transmittedBytes}/${totalSize} bytes)")
                        }
                    }
                    override fun receptionProgress(receivedBytes: Int, acknowledgedBytes: Int, totalSize: Int) {
                        runOnUiThread { onActivity("Receiving firmware response (${receivedBytes}/${totalSize} bytes)") }
                    }
                },
                /*timeOutInMs=*/120000
            )
            runOnUiThread {
                onLog("RSP 0x" + FtmCommands.FTM_CMD_FW_UPGRADE.toHex() + " <- " + formatResponse(fwResponse))
                onActivity("Firmware upload complete")
            }
            runOnUiThread { onCompleted() }
        } catch (e: STException) {
            runOnUiThread { onError(e) }
        } catch (e: InterruptedException) {
            runOnUiThread { onError(e) }
        }
    }

    private suspend fun uploadFirmwareViaFtmBinary(
        uri: Uri?,
        onProgress: (phase: String, transmitted: Int, acknowledged: Int, total: Int) -> Unit,
        onCompleted: () -> Unit,
        onError: (Throwable?) -> Unit,
        onLog: (String) -> Unit,
        onActivity: (String) -> Unit
    ) {
        val nfcTag = currentNfcTag as? ST25DVTag ?: return
        if (uri == null) return

        val content = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return
        runOnUiThread { onLog("Firmware file content (first 512 bytes): " + content.toHexString(maxBytesToShow = 512)) }

        val ftm = FtmCommands(nfcTag)
        ftm.setMinTimeInMsBetweenSendCmds(15)
        ftm.setMinTimeInMsWhenWaitingAck(15)
        ftm.setMinTimeInMsBetweenReceiveCmds(20)
        ftm.setSegmentLength(1)
        try {
            // Send the firmware file
            onProgress("Uploading firmware", 0, 0, content.size)
            runOnUiThread {
                onActivity("Sending firmware (${content.size} bytes)")
                onLog("CMD 0x" + 0x04.toHex() + " -> <" + content.size + " bytes>")
            }

//            ftm.setFastCommandUsage(true)
            val fwResponse: Any? = ftm.sendCmdAndWaitForCompletion(
                /*cmdId=*/0x04,
                /*data=*/content,
                /*isErrorControlNeeded=*/false,
                /*isResponseExpected=*/true,
                /*transferProgressionListener=*/object : FtmProtocol.TransferProgressionListener {
                    override fun transmissionProgress(transmittedBytes: Int, acknowledgedBytes: Int, totalSize: Int) {
                        runOnUiThread {
                            onProgress("Uploading firmware", transmittedBytes, acknowledgedBytes, totalSize)
                            onActivity("Transmitting firmware (${transmittedBytes}/${totalSize} bytes)")
                        }
                    }
                    override fun receptionProgress(receivedBytes: Int, acknowledgedBytes: Int, totalSize: Int) {
                        runOnUiThread { onActivity("Receiving firmware response (${receivedBytes}/${totalSize} bytes)") }
                    }
                },
                /*timeOutInMs=*/120000
            )
            runOnUiThread {
                onLog("RSP 0x" + 0x04.toHex() + " <- " + formatResponse(fwResponse))
                onActivity("Firmware upload complete")
            }
            runOnUiThread { onCompleted() }
        } catch (e: STException) {
            runOnUiThread { onError(e) }
        } catch (e: InterruptedException) {
            runOnUiThread { onError(e) }
        }
    }

    private suspend fun sendTestFtmCommand(
        onLog: (String) -> Unit,
        onActivity: (String) -> Unit,
        onCompleted: () -> Unit,
        onError: (Throwable?) -> Unit
    ) {
        val nfcTag = currentNfcTag as? ST25DVTag ?: return
        val ftm = FtmCommands(nfcTag)
        val testCmd=0x66;
        try {
            runOnUiThread {
                onActivity("Sending test command")
                onLog("CMD 0x" + 0x66.toHex() + " -> []")
            }
            val response: Any? = ftm.sendCmdAndWaitForCompletion(
                
                /*cmdId=*/0x66,
                /*data=*/byteArrayOf(),
                /*isErrorControlNeeded=*/false,
                /*isResponseExpected=*/true,
                /*transferProgressionListener=*/object : FtmProtocol.TransferProgressionListener {
                    override fun transmissionProgress(transmittedBytes: Int, acknowledgedBytes: Int, totalSize: Int) {
                        runOnUiThread {
                            onActivity("Transmitted test (${transmittedBytes}/${totalSize} bytes)")
                        }
                    }
                    override fun receptionProgress(receivedBytes: Int, acknowledgedBytes: Int, totalSize: Int) {
                        runOnUiThread {
                            onActivity("Receiving test response (${receivedBytes}/${totalSize} bytes)")
                        }
                    }
                },
                /*timeOutInMs=*/FtmCommands.DEFAULT_FTM_TIME_OUT_IN_MS
            )
            runOnUiThread {
                onLog("RSP 0x" + 0x66.toHex() + " <- " + formatResponse(response))
                onActivity("Test command completed")
                onCompleted()
            }
        } catch (e: STException) {
            runOnUiThread { onError(e) }
        } catch (e: InterruptedException) {
            runOnUiThread { onError(e) }
        }
    }
}

@Composable
private fun NfcFirmwarePage(
    modifier: Modifier = Modifier,
    nfcAvailable: Boolean,
    tagName: String?,
    uid: String?,
    onPickAndUploadUf2: (
        uri: Uri?,
        onProgress: (phase: String, transmitted: Int, acknowledged: Int, total: Int) -> Unit,
        onCompleted: () -> Unit,
        onError: (Throwable?) -> Unit,
        onLog: (String) -> Unit,
        onActivity: (String) -> Unit
    ) -> Unit,
    onPickAndUploadBinary: (
        uri: Uri?,
        onProgress: (phase: String, transmitted: Int, acknowledged: Int, total: Int) -> Unit,
        onCompleted: () -> Unit,
        onError: (Throwable?) -> Unit,
        onLog: (String) -> Unit,
        onActivity: (String) -> Unit
    ) -> Unit,
    onSendTest: (
        onLog: (String) -> Unit,
        onActivity: (String) -> Unit,
        onCompleted: () -> Unit,
        onError: (Throwable?) -> Unit
    ) -> Unit
) {
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var phase by remember { mutableStateOf<String?>(null) }
    var transmitted by remember { mutableStateOf(0) }
    var acknowledged by remember { mutableStateOf(0) }
    var total by remember { mutableStateOf(0) }
    var inProgress by remember { mutableStateOf(false) }
    val ackProgress: Float? = remember(acknowledged, total, inProgress) {
        if (!inProgress || total == 0) null else acknowledged.toFloat() / total.toFloat()
    }
    val txProgress: Float? = remember(transmitted, total, inProgress) {
        if (!inProgress || total == 0) null else transmitted.toFloat() / total.toFloat()
    }
    var currentActivity by remember { mutableStateOf<String?>(null) }
    val logs = remember { mutableStateListOf<String>() }
    val scrollState = rememberScrollState()

    var startTime by remember { mutableStateOf<Long?>(null) }
    var bytesPerSecond by remember { mutableStateOf(0f) }

    val pickerUf2 = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        selectedUri = uri
        inProgress = true
        phase = "Preparing"
        currentActivity = null
        transmitted = 0
        acknowledged = 0
        total = 0
        startTime = System.currentTimeMillis()
        bytesPerSecond = 0f
        onPickAndUploadUf2(
            uri,
              { p, tx, ack, t ->
                phase = p
                transmitted = tx
                acknowledged = ack
                total = t
                  startTime?.let { st ->
                      val elapsedSeconds = (System.currentTimeMillis() - st) / 1000f
                      if (elapsedSeconds > 0) {
                          bytesPerSecond = tx / elapsedSeconds
                      }
                  }
            },
            {
                inProgress = false
                phase = "Completed"
                startTime = null
            },
            {
                inProgress = false
                phase = "Failed"
                startTime = null
            },
            { line ->
                logs.add(line)
            },
            { activity ->
                currentActivity = activity
            }
        )
    }

    val pickerBinary = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        selectedUri = uri
        inProgress = true
        phase = "Preparing"
        currentActivity = null
        transmitted = 0
        acknowledged = 0
        total = 0
        startTime = System.currentTimeMillis()
        bytesPerSecond = 0f
        onPickAndUploadBinary(
            uri,
            { p, tx, ack, t ->
                phase = p
                transmitted = tx
                acknowledged = ack
                total = t
                startTime?.let { st ->
                    val elapsedSeconds = (System.currentTimeMillis() - st) / 1000f
                    if (elapsedSeconds > 0) {
                        bytesPerSecond = tx / elapsedSeconds
                    }
                }
            },
            {
                inProgress = false
                phase = "Completed"
                startTime = null
            },
            {
                inProgress = false
                phase = "Failed"
                startTime = null
            },
            { line ->
                logs.add(line)
            },
            { activity ->
                currentActivity = activity
            }
        )
    }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (nfcAvailable) "Tap an ST25DVC tag to connect" else "NFC not available on this device",
            style = MaterialTheme.typography.titleMedium
        )

        Text(text = "Tag: ${tagName ?: "<none>"}")
        Text(text = "UID: ${uid ?: "<none>"}")

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { pickerUf2.launch(arrayOf("application/octet-stream", "*/*")) }, enabled = tagName != null && !inProgress) {
            Text("Select UF2 firmware and upload via FTM")
        }
        Button(onClick = { pickerBinary.launch(arrayOf("application/octet-stream", "*/*")) }, enabled = tagName != null && !inProgress) {
            Text("Select binary firmware and upload via FTM")
        }
        Button(onClick = {
            inProgress = true
            phase = "Testing"
            currentActivity = null
            logs.clear()
            onSendTest(
                { line -> logs.add(line) },
                { activity -> currentActivity = activity },
                {
                    inProgress = false
                    phase = "Test completed"
                },
                {
                    inProgress = false
                    phase = "Test failed"
                }
            )
        }, enabled = tagName != null && !inProgress) {
            Text("Send test command")
        }
        currentActivity?.let { Text(text = "Activity: $it") }
        if (txProgress != null || ackProgress != null) {
            txProgress?.let {
                Text(text = "Transmitted: ${transmitted}/${total} bytes")
                LinearProgressIndicator(
                progress = { it },
                    color = ProgressIndicatorDefaults.linearColor,
                trackColor = ProgressIndicatorDefaults.linearTrackColor,
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                )
            }
            ackProgress?.let {
                Text(text = "Acknowledged: ${acknowledged}/${total} bytes")
                LinearProgressIndicator(
                progress = { it },
                    color = ProgressIndicatorDefaults.linearColor,
                trackColor = ProgressIndicatorDefaults.linearTrackColor,
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                )
            }
            if (bytesPerSecond > 0) {
                Text(text = "Speed: %.1f B/s".format(bytesPerSecond))
            }
            Text(text = phase ?: "")
        } else if (inProgress) {
            LinearProgressIndicator()
            Text(text = phase ?: "")
        }

        if (logs.isNotEmpty()) {
            Text(text = "Log:")
            Column(modifier = Modifier.verticalScroll(scrollState)) {
                logs.forEach { line ->
                    Text(text = line)
                }
            }
        }
    }
}

// Helpers for formatting
private fun Int.toHex(): String = this.toUInt().toString(16).uppercase().padStart(2, '0')
private fun Byte.toHex(): String = this.toInt().toString(16).uppercase().padStart(2, '0')

private fun ByteArray.toHexString(maxBytesToShow: Int = 64): String {
    val size = this.size
    val show = if (size > maxBytesToShow) maxBytesToShow else size
    val head = joinToString(separator = " ", limit = show) { b -> (b.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0') }
    return if (size > maxBytesToShow) "$head … (${size} bytes)" else head
}

private fun formatResponse(response: Any?): String = when (response) {
    null -> "<no response>"
    is ByteArray -> response.toHexString()
    is Array<*> -> "Array(${response.size})"
    else -> response.toString()
}
