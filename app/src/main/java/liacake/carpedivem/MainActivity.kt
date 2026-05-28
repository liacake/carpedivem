package liacake.carpedivem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import liacake.carpedivem.ui.navigation.YgoNavHost
import liacake.carpedivem.ui.theme.YgoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YgoTheme {
                YgoNavHost()
            }
        }
    }
}
