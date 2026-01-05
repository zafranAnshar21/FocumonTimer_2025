import android.net.Uri
import com.example.focumontimer.presentation.home.FocusMode

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object FocusTimer : Screen("focus_timer/{focusMode}") {
        fun createRoute(focusMode: FocusMode) = "focus_timer/${focusMode.name}"
    }
    object CustomizeTimer : Screen("customize_timer")
    object Permission : Screen("permission/{blockedPackages}") {
        fun createRoute(blockedPackages: List<String>): String {
            val encoded = Uri.encode(blockedPackages.joinToString(","))
            return "permission/$encoded"
        }
    }
    object ActiveTimer : Screen("active_timer/{blockedPackages}/{durationSeconds}/{tag}") {
        fun createRoute(blockedPackages: List<String>, durationSeconds: Int, tag: String): String {
            val encodedPackages = Uri.encode(blockedPackages.joinToString(","))
            val encodedTag = Uri.encode(tag)
            return "active_timer/$encodedPackages/$durationSeconds/$encodedTag"
        }
    }
    object Progress : Screen("progress")
    object Settings : Screen("settings")
    object Failed : Screen("failed/{pointsLost}") {
        fun createRoute(pointsLost: Int) = "failed/$pointsLost"
    }
    object Success : Screen("success/{pointsEarned}/{didLevelUp}") {
        fun createRoute(pointsEarned: Int, didLevelUp: Boolean) = "success/$pointsEarned/$didLevelUp"
    }
}