package com.northfield.depositlens

import android.app.Application
import com.northfield.depositlens.data.ai.RoomDeltaAnalyzer
import com.northfield.depositlens.data.billing.BillingRepository
import com.northfield.depositlens.data.local.DepositLensDatabase
import com.northfield.depositlens.data.local.PdfReportExporter
import com.northfield.depositlens.data.local.PhotoEvidenceProcessor
import com.northfield.depositlens.data.local.PreferencesStore
import com.northfield.depositlens.data.sync.CloudSyncRepository

class DepositLensApp : Application() {

    lateinit var database: DepositLensDatabase
        private set
    lateinit var preferencesStore: PreferencesStore
        private set
    lateinit var billingRepository: BillingRepository
        private set
    lateinit var photoEvidenceProcessor: PhotoEvidenceProcessor
        private set
    lateinit var pdfReportExporter: PdfReportExporter
        private set
    lateinit var roomDeltaAnalyzer: RoomDeltaAnalyzer
        private set
    lateinit var cloudSyncRepository: CloudSyncRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = DepositLensDatabase.getInstance(this)
        preferencesStore = PreferencesStore(this)
        billingRepository = BillingRepository(this, preferencesStore).apply {
            startConnection()
        }
        photoEvidenceProcessor = PhotoEvidenceProcessor(this)
        pdfReportExporter = PdfReportExporter(this)
        roomDeltaAnalyzer = RoomDeltaAnalyzer(this)
        cloudSyncRepository = CloudSyncRepository(this, preferencesStore)
    }
}
