package com.bsx.app

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/** Minimal starting screen. Feature code will be added in separate, testable steps. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "BSX — base initiale"
            textSize = 20f
            setPadding(32, 32, 32, 32)
        })
    }
}
