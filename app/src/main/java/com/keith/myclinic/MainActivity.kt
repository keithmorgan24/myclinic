package com.keith.myclinic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.keith.myclinic.data.sync.FifoSyncWorker
import com.keith.myclinic.navigation.AppNavigation
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.theme.MyclinicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule background FIFO queue sync worker
        FifoSyncWorker.schedulePeriodicSync(applicationContext)

        setContent {
            MyclinicTheme {
                val navController = rememberNavController()
                val viewModel: ClinicViewModel = viewModel()

                AppNavigation(
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}
