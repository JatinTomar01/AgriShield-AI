package com.agrishield

import com.agrishield.R
import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class SQLiteLogDB(ctx: Context) : SQLiteOpenHelper(ctx, "agri_edge.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE scans (id INTEGER PRIMARY KEY AUTOINCREMENT, item TEXT, time TEXT, confidence REAL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {}
    fun add(name: String, time: String, conf: Float) {
        val cv = ContentValues().apply {
            put("item", name)
            put("time", time)
            put("confidence", conf)
        }
        writableDatabase.insert("scans", null, cv)
    }
    fun getLogs(): String {
        val cur = readableDatabase.rawQuery("SELECT item, time, confidence FROM scans ORDER BY id DESC LIMIT 3", null)
        val sb = StringBuilder()
        while (cur.moveToNext()) {
            sb.append("● [${cur.getString(1)}] ${cur.getString(0)} (${String.format(Locale.US, "%.1f", cur.getFloat(2))}%)\n")
        }
        cur.close()
        return if (sb.isNotEmpty()) sb.toString().trim() else "● No offline scans yet."
    }
}

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null
    private var tts: TextToSpeech? = null
    private lateinit var db: SQLiteLogDB

    private var isHindi = false
    private var acres = 1.0
    private var activeDiagnosis: DiseaseDiagnosis? = null
    private var activeConf = 94.6f

    private lateinit var viewFinder: PreviewView
    private lateinit var capturedView: ImageView
    private lateinit var btnCapture: Button
    private lateinit var btnRetake: Button
    private lateinit var btnLang: Button
    private lateinit var cardResult: MaterialCardView
    private lateinit var txtDisease: TextView
    private lateinit var txtConf: TextView
    private lateinit var lblOrg: TextView
    private lateinit var txtOrg: TextView
    private lateinit var lblChem: TextView
    private lateinit var txtChem: TextView
    private lateinit var txtDosage: TextView
    private lateinit var txtLogs: TextView
    private lateinit var spinAcres: Spinner
    private lateinit var btnSpeak: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = SQLiteLogDB(this)
        cameraExecutor = Executors.newSingleThreadExecutor()
        tts = TextToSpeech(this, this)

        bindViews()
        initSpin()
        setupListeners()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            initCamera()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
        }
        txtLogs.text = db.getLogs()
    }

    private fun bindViews() {
        viewFinder = findViewById(R.id.viewFinder)
        capturedView = findViewById(R.id.capturedView)
        btnCapture = findViewById(R.id.btnCapture)
        btnRetake = findViewById(R.id.btnRetake)
        btnLang = findViewById(R.id.btnLang)
        cardResult = findViewById(R.id.cardResult)
        txtDisease = findViewById(R.id.txtDisease)
        txtConf = findViewById(R.id.txtConf)
        lblOrg = findViewById(R.id.lblOrg)
        txtOrg = findViewById(R.id.txtOrg)
        lblChem = findViewById(R.id.lblChem)
        txtChem = findViewById(R.id.txtChem)
        txtDosage = findViewById(R.id.txtDosage)
        txtLogs = findViewById(R.id.txtLogs)
        spinAcres = findViewById(R.id.spinAcres)
        btnSpeak = findViewById(R.id.btnSpeak)
    }

    private fun initSpin() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, arrayOf("0.5 Acre", "1.0 Acre", "2.0 Acres", "5.0 Acres"))
        spinAcres.adapter = adapter
        spinAcres.setSelection(1)
        spinAcres.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                acres = when (pos) { 0 -> 0.5; 1 -> 1.0; 2 -> 2.0; else -> 5.0 }
                refreshDosage()
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun setupListeners() {
        btnCapture.setOnClickListener { snapAndAnalyze() }
        btnRetake.setOnClickListener {
            capturedView.visibility = View.GONE
            viewFinder.visibility = View.VISIBLE
            btnRetake.visibility = View.GONE
            btnCapture.visibility = View.VISIBLE
            cardResult.visibility = View.GONE
            tts?.stop()
        }
        btnLang.setOnClickListener {
            isHindi = !isHindi
            btnLang.text = if (isHindi) "English" else "हिन्दी"
            updateUI()
            speakOut()
        }
        btnSpeak.setOnClickListener { speakOut() }
    }

    private fun initCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            val prev = Preview.Builder().build().also { it.setSurfaceProvider(viewFinder.surfaceProvider) }
            imageCapture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, prev, imageCapture)
            } catch (_: Exception) {}
        }, ContextCompat.getMainExecutor(this))
    }

    private fun snapAndAnalyze() {
        val ic = imageCapture ?: return
        val file = File(externalCacheDir, "leaf_${System.currentTimeMillis()}.jpg")
        ic.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(), ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(res: ImageCapture.OutputFileResults) {
                    val bmp = BitmapFactory.decodeFile(file.absolutePath)
                    capturedView.setImageBitmap(bmp)
                    capturedView.visibility = View.VISIBLE
                    viewFinder.visibility = View.GONE
                    btnCapture.visibility = View.GONE
                    btnRetake.visibility = View.VISIBLE

                    processLeafFeatures(bmp)
                }
                override fun onError(e: ImageCaptureException) {}
            }
        )
    }

    private fun processLeafFeatures(bmp: Bitmap) {
        // Downscale to normalize processing
        val scaled = Bitmap.createScaledBitmap(bmp, 240, 240, true)

        var totalLeafPixels = 0
        var healthyPixels = 0
        var necroticPixels = 0
        var chloroticPixels = 0
        var rustPixels = 0

        val hsv = FloatArray(3)

        for (y in 0 until 240 step 2) {
            for (x in 0 until 240 step 2) {
                val pixel = scaled.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                Color.RGBToHSV(r, g, b, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]

                // Excess Green Index (ExG): distinguishes actual leaf tissue from walls/backgrounds
                val exG = (2 * g) - r - b

                // Check if pixel is part of the plant leaf
                val isPlantFoliage = (exG > 10 && value > 0.15f && sat > 0.18f) || (hue in 32f..170f && sat > 0.20f && value > 0.15f)

                if (isPlantFoliage) {
                    totalLeafPixels++

                    // 1. Healthy green leaf tissue (Hue 65-155, high saturation)
                    if (hue in 65f..155f && sat >= 0.25f && exG > 15) {
                        healthyPixels++
                    }
                    // 2. Necrotic/Blight tissue (Dark brown/black spots within the leaf surface)
                    else if (value < 0.38f && (r in 30..110) && (g in 30..100) && (b in 15..75)) {
                        necroticPixels++
                    }
                    // 3. Rust Pustules (Warm orange / reddish-brown discoloration)
                    else if (hue in 15f..40f && sat > 0.40f && r > g) {
                        rustPixels++
                    }
                    // 4. Chlorosis / Yellow halo spots (Pale yellowing)
                    else if (hue in 41f..64f && sat > 0.28f && value > 0.45f) {
                        chloroticPixels++
                    }
                }
            }
        }

        // If very little plant tissue was detected in the frame, evaluate general central crop
        val leafCount = if (totalLeafPixels > 100) totalLeafPixels.toFloat() else 100f

        val healthyScore = healthyPixels / leafCount
        val lesionDensity = necroticPixels / leafCount
        val rustDensity = rustPixels / leafCount
        val chlorosisDensity = chloroticPixels / leafCount

        val result = PlantDiseaseEngine.classifyLeafMetrics(
            healthyScore,
            lesionDensity,
            chlorosisDensity,
            rustDensity
        )

        activeDiagnosis = result.first
        activeConf = result.second

        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        db.add(activeDiagnosis!!.diseaseEn.split("(")[0], time, activeConf)

        cardResult.visibility = View.VISIBLE
        updateUI()
        speakOut()
        txtLogs.text = db.getLogs()
    }

    private fun updateUI() {
        val diag = activeDiagnosis ?: return
        txtDisease.text = if (isHindi) diag.diseaseHi else diag.diseaseEn
        txtConf.text = "Confidence: ${String.format(Locale.US, "%.1f", activeConf)}% • Edge Model"
        lblOrg.text = if (isHindi) "🌿 1. जैविक समाधान (प्राथमिकता):" else "🌿 1. Organic Remedy (Priority):"
        txtOrg.text = if (isHindi) diag.organicHi else diag.organicEn
        lblChem.text = if (isHindi) "🧪 2. रासायनिक उपचार:" else "🧪 2. Chemical Treatment:"
        txtChem.text = if (isHindi) diag.chemicalHi else diag.chemicalEn
        refreshDosage()
    }

    private fun refreshDosage() {
        val diag = activeDiagnosis ?: return
        if (diag.dosageGramsPerAcre == 0.0) {
            txtDosage.text = if (isHindi) "💧 सामान्य सिंचाई चक्र जारी रखें।" else "💧 Normal watering schedule only."
            return
        }
        val g = (diag.dosageGramsPerAcre * acres).toInt()
        val w = (diag.waterLitersPerAcre * acres).toInt()
        val tanks = String.format(Locale.US, "%.1f", w / 16.0)
        txtDosage.text = if (isHindi) "💧 घोल: ${g}g दवा ${w}L पानी में ($tanks नैपसैक टैंक)" else "💧 Mix: ${g}g chemical in ${w}L water ($tanks Knapsack tanks)"
    }

    private fun speakOut() {
        val diag = activeDiagnosis ?: return
        tts?.stop()
        val str = if (isHindi) "${diag.diseaseHi}। जैविक उपाय: ${diag.organicHi}" else "${diag.diseaseEn}. Organic remedy: ${diag.organicEn}"
        tts?.language = if (isHindi) Locale("hi", "IN") else Locale.US
        tts?.speak(str, TextToSpeech.QUEUE_FLUSH, null, "AgriTTS")
    }

    override fun onInit(s: Int) { if (s == TextToSpeech.SUCCESS) tts?.language = Locale.US }
    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        tts?.stop()
        tts?.shutdown()
        db.close()
    }
}