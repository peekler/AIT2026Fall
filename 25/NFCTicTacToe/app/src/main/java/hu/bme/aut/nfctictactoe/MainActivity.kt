package hu.bme.aut.nfctictactoe

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.content.IntentFilter.MalformedMimeTypeException
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.view.View
import android.widget.Toast
import java.io.IOException

class MainActivity : AppCompatActivity(), GameView.GameStateListener {
    private var mNfcAdapter: NfcAdapter? = null
    private var mNfcPendingIntent: PendingIntent? = null
    private var inWriteMode = false
    private var gameView: GameView? = null
    private var fieldStateToSave = "1#0,0,0;0,0,0;0,0,0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        mNfcAdapter = NfcAdapter.getDefaultAdapter(this)
        mNfcPendingIntent = PendingIntent.getActivity(
            this, 0, Intent(
                this,
                javaClass
            ).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_MUTABLE
        )
        // Intent filters for exchanging over p2p.
        val ndefDetected = IntentFilter(
            NfcAdapter.ACTION_NDEF_DISCOVERED
        )
        try {
            ndefDetected.addDataType("text/plain")
        } catch (e: MalformedMimeTypeException) {
        }

        gameView = findViewById<View?>(R.id.gameView) as GameView
        gameView!!.setGameStateListener(this)
    }

    public override fun onResume() {
        super.onResume()
        if (!inWriteMode) {
            val payload = getNdefPayloadFromIntent(intent)
            if (payload != null) {
                gameView?.initField(payload)
            } else if (gameView != null && !gameView!!.isInitialized) {
                gameView!!.initField("1#0,0,0;0,0,0;0,0,0")
            }
        }
    }

    private fun getNdefPayloadFromIntent(intent: Intent?): String? {
        if (intent == null) return null

        val rawMsgs = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
        if (rawMsgs != null && rawMsgs.isNotEmpty()) {
            for (rawMsg in rawMsgs) {
                val ndefMsg = rawMsg as? NdefMessage ?: continue
                for (record in ndefMsg.records) {
                    val payloadStr = String(record.payload)
                    if (payloadStr.contains("#")) {
                        return payloadStr
                    }
                }
            }
        }

        val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
        if (tag != null) {
            try {
                val ndef = Ndef.get(tag)
                if (ndef != null) {
                    ndef.connect()
                    val ndefMsg = ndef.cachedNdefMessage ?: ndef.ndefMessage
                    try { ndef.close() } catch (_: Exception) {}
                    if (ndefMsg != null) {
                        for (record in ndefMsg.records) {
                            val payloadStr = String(record.payload)
                            if (payloadStr.contains("#")) {
                                return payloadStr
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }

    private fun enableTagWriteMode() {
        inWriteMode = true
        mNfcAdapter?.enableForegroundDispatch(
            this, mNfcPendingIntent, null, null
        )
    }

    override fun onNewIntent(intent: Intent) {
        setIntent(intent)
        if (inWriteMode) {
            val detectedTag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)

            if (detectedTag != null && fieldStateToSave != "") {
                val record = createCustomRecord(fieldStateToSave)
                val aarRecord = NdefRecord.createApplicationRecord(packageName)

                val msg = NdefMessage(arrayOf(record, aarRecord))

                if (writeTag(msg, detectedTag)) {
                    Toast.makeText(
                        this, "Success: game state saved!",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    Toast.makeText(this, "Write failed", Toast.LENGTH_LONG)
                        .show()
                }
            }
        } else {
            val payload = getNdefPayloadFromIntent(intent)
            if (payload != null) {
                gameView?.initField(payload)
            }
        }
        super.onNewIntent(intent)
    }

    fun createCustomRecord(aData: String): NdefRecord {
        val payload = aData.toByteArray()
        return NdefRecord.createExternal(packageName, "externalType", payload)
    }

    fun writeTag(message: NdefMessage, tag: Tag?): Boolean {
        if (tag == null) return false
        val size = message.toByteArray().size
        try {
            val ndef = Ndef.get(tag)
            if (ndef != null) {
                ndef.connect()
                if (!ndef.isWritable) {
                    try { ndef.close() } catch (_: Exception) {}
                    return false
                }
                if (ndef.maxSize < size) {
                    try { ndef.close() } catch (_: Exception) {}
                    return false
                }
                ndef.writeNdefMessage(message)
                try { ndef.close() } catch (_: Exception) {}
                return true
            } else {
                val format = NdefFormatable.get(tag)
                if (format != null) {
                    try {
                        format.connect()
                        format.format(message)
                        try { format.close() } catch (_: Exception) {}
                        return true
                    } catch (e: IOException) {
                        return false
                    }
                } else {
                    return false
                }
            }
        } catch (e: Exception) {
            return false
        }
    }

    fun onClick(v: View?) {
        enableTagWriteMode()
    }

    fun onClearClick(v: View?) {
        gameEnded()
        Toast.makeText(
            this,
            "Please put the device near to NFC tag to clear the board!",
            Toast.LENGTH_LONG
        ).show()

    }


    override fun playerMoved(aFieldState: String) {
        fieldStateToSave = aFieldState
        enableTagWriteMode()
    }

    override fun gameEnded() {
        fieldStateToSave = "1#0,0,0;0,0,0;0,0,0"
        enableTagWriteMode()
    }
}