package com.alok.resumemind.app

import android.app.Application
import com.alok.resumemind.di.AppContainer
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader


class ResumeAnalyzerApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }

    override fun onCreate() {
        super.onCreate()

        PDFBoxResourceLoader.init(this)
    }
}
