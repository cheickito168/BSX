package com.bsx.app

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnProfiles: Button
    private lateinit var etProfileName: EditText
    private lateinit var etProfileNotes: EditText
    private lateinit var tvProfilesList: TextView
    private lateinit var btnSaveProfile: Button

    private var isRunning = false
    private val WATCHER_REQUEST_CODE = 1001
    private val NOTIFICATION_PERMISSION_CODE = 1002
    private val OVERLAY_PERMISSION_CODE = 1003

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Vérifier si on vient du Watcher pour demander l'overlay
        if (intent?.getBooleanExtra("req_overlay", false) == true) {
            checkOverlayPermission()
        }

        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
        loadProfiles()
        
        // Vérifier les permissions au démarrage
        checkPermissions()
    }

    private fun initViews() {
        tvStatus = findViewById(R.id.tvStatus)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        btnProfiles = findViewById(R.id.btnProfiles)
        etProfileName = findViewById(R.id.etProfileName)
        etProfileNotes = findViewById(R.id.etProfileNotes)
        tvProfilesList = findViewById(R.id.tvProfilesList)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)
    }

    private fun setupListeners() {
        btnStart.setOnClickListener {
            if (!isRunning) {
                startService()
            } else {
                showToast("Le service est déjà en cours")
            }
        }

        btnStop.setOnClickListener {
            if (isRunning) {
                stopService()
            } else {
                showToast("Le service n'est pas en cours")
            }
        }

        btnProfiles.setOnClickListener {
            // Ouvrir la liste des profils ou passer à un autre écran si nécessaire
            // Pour l'instant, on affiche juste une alerte
            Toast.makeText(this, "Gestion des profils (à implémenter)", Toast.LENGTH_SHORT).show()
        }

        btnSaveProfile.setOnClickListener {
            saveProfile()
        }
    }

    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !Cfg.isForegroundServiceEnabled()) {
            // Permission spéciale pour Android O+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.FOREGROUND_SERVICE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.FOREGROUND_SERVICE)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), NOTIFICATION_PERMISSION_CODE)
        } else {
            updateUI(true)
        }
    }

    private fun checkOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivityForResult(intent, OVERLAY_PERMISSION_CODE)
        } else {
            updateUI(true)
        }
    }

    private fun startService() {
        val pkg = packageName
        val ver = packageManager.getPackageInfo(pkg, 0).versionCode
        val intent = Intent(this, Watcher::class.java).apply {
            putExtra("pkg", pkg)
            putExtra("ver", ver)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        
        isRunning = true
        updateUI(true)
        showToast("BSX démarré")
    }

    private fun stopService() {
        val intent = Intent(this, Watcher::class.java)
        stopService(intent)
        isRunning = false
        updateUI(false)
        showToast("BSX arrêté")
    }

    private fun updateUI(running: Boolean) {
        btnStart.isEnabled = !running
        btnStop.isEnabled = running
        tvStatus.text = if (running) "BSX est actif" else "BSX est inactif"
        btnStart.visibility = if (running) android.view.View.GONE else android.view.View.VISIBLE
        btnStop.visibility = if (running) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun saveProfile() {
        val name = etProfileName.text.toString().trim()
        val notes = etProfileNotes.text.toString().trim()

        if (name.isEmpty()) {
            showToast("Veuillez entrer un nom de profil")
            return
        }

        // Sauvegarder le profil localement
        Cfg.saveLocalProfile(name, notes)
        
        // Mettre à jour la liste
        loadProfiles()
        
        // Vider les champs
        etProfileName.text.clear()
        etProfileNotes.text.clear()
        
        showToast("Profil '$name' enregistré")
    }

    private fun loadProfiles() {
        val profiles = Cfg.getLocalProfiles()
        if (profiles.isEmpty()) {
            tvProfilesList.text = "Aucun profil enregistré."
        } else {
            val profileText = profiles.joinToString("\n\n") { p ->
                "${p.name}\n${p.notes}"
            }
            tvProfilesList.text = profileText
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                updateUI(true)
            } else {
                showToast("Permissions refusées")
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == OVERLAY_PERMISSION_CODE) {
            if (Settings.canDrawOverlays(this)) {
                updateUI(true)
            } else {
                showToast("Permission d'affichage par-dessus refusée")
            }
        }
    }
}