package hu.bme.aut.nfcreadwritedemo

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private var nfcAdapter: NfcAdapter? = null
    private lateinit var nfcPendingIntent: PendingIntent
    private var isWriteMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        nfcPendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_MUTABLE
        )

        val btnEnableWrite = findViewById<Button>(R.id.btnEnableWrite)
        btnEnableWrite.setOnClickListener {
            enableTagWriteMode()
        }

        processNfcIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        enableForegroundDispatch()
        processNfcIntent(intent)
    }

    override fun onPause() {
        super.onPause()
        disableForegroundDispatch()
    }

    private fun enableForegroundDispatch() {
        val adapter = nfcAdapter ?: return
        val tagDetected = IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)
        val ndefDetected = IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED).apply {
            try {
                addDataType("*/*")
            } catch (e: Exception) {
                // ignore
            }
        }
        val techDetected = IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)
        val writeTagFilters = arrayOf(ndefDetected, tagDetected, techDetected)
        adapter.enableForegroundDispatch(this, nfcPendingIntent, writeTagFilters, null)
    }

    private fun disableForegroundDispatch() {
        nfcAdapter?.disableForegroundDispatch(this)
    }

    private fun enableTagWriteMode() {
        isWriteMode = true
        enableForegroundDispatch()
        Toast.makeText(this, "Touch an NFC tag to write", Toast.LENGTH_SHORT).show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        if (isWriteMode) {
            val action = intent.action
            if (action == NfcAdapter.ACTION_TAG_DISCOVERED ||
                action == NfcAdapter.ACTION_NDEF_DISCOVERED ||
                action == NfcAdapter.ACTION_TECH_DISCOVERED) {

                val etNfcToWrite = findViewById<EditText>(R.id.etNfcToWrite)
                val detectedTag: Tag? = getExtraTag(intent)

                val record1 = NdefRecord.createTextRecord("en", etNfcToWrite.text.toString())
                val record2 = NdefRecord.createUri("sms:+36301234567?body=Hello NFC BME")
                val record3 = NdefRecord.createUri("tel:+36301234567")
                val record4 = NdefRecord.createUri("http://www.bme.hu")
                val aarRecord = NdefRecord.createApplicationRecord(packageName)

                val msg = NdefMessage(arrayOf(record1, record2, record3, record4, aarRecord))
                if (detectedTag != null && writeTag(msg, detectedTag)) {
                    Toast.makeText(this, "Success write operation!", Toast.LENGTH_LONG).show()
                    isWriteMode = false
                } else {
                    Toast.makeText(this, "Failed to write!", Toast.LENGTH_LONG).show()
                }
            }
        }

        processNfcIntent(intent)
    }

    private fun processNfcIntent(intent: Intent) {
        val action = intent.action
        if (action == NfcAdapter.ACTION_NDEF_DISCOVERED ||
            action == NfcAdapter.ACTION_TAG_DISCOVERED ||
            action == NfcAdapter.ACTION_TECH_DISCOVERED) {

            val tvStatus = findViewById<TextView>(R.id.tvStatus)
            val recordsList = mutableListOf<String>()

            // 1. Try to read NDEF messages from intent extras safely
            val ndefMessages = getNdefMessagesFromIntent(intent)
            if (ndefMessages.isNotEmpty()) {
                for (msg in ndefMessages) {
                    for (record in msg.records) {
                        recordsList.add(parseRecordPayload(record))
                    }
                }
            } else {
                // 2. Fallback: Read directly from Tag object
                val tag = getExtraTag(intent)
                if (tag != null) {
                    val ndef = Ndef.get(tag)
                    if (ndef != null) {
                        val cachedMsg = ndef.cachedNdefMessage
                        if (cachedMsg != null) {
                            for (record in cachedMsg.records) {
                                recordsList.add(parseRecordPayload(record))
                            }
                        } else {
                            try {
                                ndef.connect()
                                val msg = ndef.ndefMessage
                                if (msg != null) {
                                    for (record in msg.records) {
                                        recordsList.add(parseRecordPayload(record))
                                    }
                                }
                                ndef.close()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }
            }

            if (recordsList.isNotEmpty()) {
                tvStatus.text = recordsList.joinToString(separator = "\n")
            }
        }
    }

    private fun getNdefMessagesFromIntent(intent: Intent): List<NdefMessage> {
        val messages = mutableListOf<NdefMessage>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                val rawMsgs = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES, Parcelable::class.java)
                if (!rawMsgs.isNullOrEmpty()) {
                    for (item in rawMsgs) {
                        if (item is NdefMessage) {
                            messages.add(item)
                        }
                    }
                    if (messages.isNotEmpty()) return messages
                }
            } catch (e: Exception) {
                // fallback below
            }
        }

        @Suppress("DEPRECATION")
        try {
            val rawMsgs = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
            if (!rawMsgs.isNullOrEmpty()) {
                for (item in rawMsgs) {
                    if (item is NdefMessage) {
                        messages.add(item)
                    }
                }
                if (messages.isNotEmpty()) return messages
            }
        } catch (e: Exception) {
            // fallback below
        }

        try {
            val rawMsgs = intent.extras?.get(NfcAdapter.EXTRA_NDEF_MESSAGES) as? Array<*>
            if (!rawMsgs.isNullOrEmpty()) {
                for (item in rawMsgs) {
                    if (item is NdefMessage) {
                        messages.add(item)
                    }
                }
            }
        } catch (e: Exception) {
            // ignore
        }

        return messages
    }

    private fun getExtraTag(intent: Intent): Tag? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                val tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG, Tag::class.java)
                if (tag != null) return tag
            } catch (e: Exception) {
                // fallback below
            }
        }

        @Suppress("DEPRECATION")
        try {
            val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
            if (tag != null) return tag
        } catch (e: Exception) {
            // fallback below
        }

        return try {
            intent.extras?.get(NfcAdapter.EXTRA_TAG) as? Tag
        } catch (e: Exception) {
            null
        }
    }

    private fun parseRecordPayload(record: NdefRecord): String {
        return when {
            record.tnf == NdefRecord.TNF_WELL_KNOWN && record.type.contentEquals(NdefRecord.RTD_TEXT) -> {
                try {
                    val payload = record.payload
                    val textEncoding = if ((payload[0].toInt() and 128) == 0) "UTF-8" else "UTF-16"
                    val languageCodeLength = payload[0].toInt() and 63
                    String(payload, languageCodeLength + 1, payload.size - languageCodeLength - 1, charset(textEncoding))
                } catch (e: Exception) {
                    String(record.payload)
                }
            }
            record.toUri() != null -> {
                record.toUri().toString()
            }
            record.tnf == NdefRecord.TNF_EXTERNAL_TYPE -> {
                "External: " + String(record.type)
            }
            else -> {
                String(record.payload)
            }
        }
    }

    private fun writeTag(message: NdefMessage, tag: Tag): Boolean {
        val size = message.toByteArray().size
        try {
            val ndef = Ndef.get(tag)
            if (ndef != null) {
                ndef.connect()
                if (!ndef.isWritable) {
                    return false
                }
                if (ndef.maxSize < size) {
                    return false
                }
                ndef.writeNdefMessage(message)
                return true
            } else {
                val format = NdefFormatable.get(tag)
                return if (format != null) {
                    try {
                        format.connect()
                        format.format(message)
                        true
                    } catch (e: IOException) {
                        false
                    }
                } else {
                    false
                }
            }
        } catch (e: Exception) {
            return false
        }
    }
}