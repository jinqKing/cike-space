package com.cike.space.memory

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner

class PhotoTestRunner : AndroidJUnitRunner() {
    // The parser and repository tests use a real Android context without starting a Spatial Stage.
    override fun newApplication(loader: ClassLoader, className: String, context: Context): Application =
        super.newApplication(loader, Application::class.java.name, context)
}
