package com.example.ui.info

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme

class InfoActivity : ComponentActivity() {

    companion object {
        const val EXTRA_TAB = "extra_tab"
        const val TAB_ABOUT = 0
        const val TAB_FAQ = 1
        const val TAB_PRIVACY = 2
        const val TAB_TERMS = 3

        fun start(context: Context, tab: Int = TAB_ABOUT) {
            val intent = Intent(context, InfoActivity::class.java).apply {
                putExtra(EXTRA_TAB, tab)
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialTab = intent.getIntExtra(EXTRA_TAB, TAB_ABOUT)

        setContent {
            MaterialTheme {
                InfoScreen(
                    initialTab = initialTab,
                    onBackClick = { finish() }
                )
            }
        }
    }
}
