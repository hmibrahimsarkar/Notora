package com.example.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.data.pref.AppPrefs
import com.example.databinding.ActivityMainBinding
import com.example.utils.UpdateChecker

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        val appPrefs = AppPrefs(this)
        AppCompatDelegate.setDefaultNightMode(
            if (appPrefs.isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Automatically check for new releases from GitHub
        UpdateChecker.checkForUpdate(this, isManualCheck = false)
    }
}
