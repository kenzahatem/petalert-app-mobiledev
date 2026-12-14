
package com.devmobile.example.petalert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.devmobile.example.petalert.presentation.navigation.PetAlertNavGraph
import com.devmobile.example.petalert.ui.theme.PetAlertTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PetAlertTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    PetAlertNavGraph()
                }
            }
        }
    }
}
