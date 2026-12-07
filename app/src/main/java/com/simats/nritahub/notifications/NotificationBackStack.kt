package com.simats.nritahub.notifications

import com.simats.nritahub.Screen

/**
 * Pure Kotlin back-stack state helper preserving clean role-home roots,
 * Notifications -> Destination -> Notifications back navigation, and
 * duplicate-free deep-link transitions.
 */
object NotificationBackStack {

    fun homeScreenForRole(role: String?): Screen {
        return when (role?.lowercase()?.trim()) {
            "admin" -> Screen.AdministratorDashboard
            "instructor" -> Screen.InstructorDashboard
            else -> Screen.StudentHome
        }
    }

    /**
     * Pushes [target] onto [stack] without creating consecutive duplicates.
     */
    fun push(stack: List<Screen>, target: Screen): List<Screen> {
        if (stack.lastOrNull() == target) return stack
        return stack + target
    }

    /**
     * Top-level tab / bottom-bar switch: keeps [roleHome] as the base entry
     * so pressing Back from a dashboard tab returns to [roleHome] cleanly.
     */
    fun switchTopLevel(roleHome: Screen, target: Screen): List<Screen> {
        return if (target == roleHome) {
            listOf(roleHome)
        } else {
            listOf(roleHome, target)
        }
    }

    /**
     * Navigates from either in-app Notifications or a system tray / deep-link intent.
     * Guarantees [roleHome] -> [Screen.Notifications] -> [target] in the back stack
     * with no consecutive duplicate screens.
     */
    fun openFromNotification(
        currentStack: List<Screen>,
        roleHome: Screen,
        target: Screen,
        fromTrayDeepLink: Boolean
    ): List<Screen> {
        if (target == Screen.Notifications) {
            return if (currentStack.lastOrNull() == Screen.Notifications) {
                currentStack
            } else {
                listOf(roleHome, Screen.Notifications)
            }
        }

        if (fromTrayDeepLink) {
            // Ensure tray / deep-link taps preserve Home -> Notifications -> Target cleanly without stacking duplicates
            return listOf(roleHome, Screen.Notifications, target)
        }

        // In-app tap from Notifications: guarantee Notifications sits directly beneath target
        val withoutTopDuplicates = currentStack.filterNot { it == target }
        val base = when {
            withoutTopDuplicates.isEmpty() -> listOf(roleHome, Screen.Notifications)
            withoutTopDuplicates.last() == Screen.Notifications -> withoutTopDuplicates
            else -> withoutTopDuplicates + Screen.Notifications
        }
        return base + target
    }

    /**
     * Pops the top screen if [stack] has an entry beneath it.
     */
    fun pop(stack: List<Screen>): List<Screen> {
        if (stack.size <= 1) return stack
        return stack.dropLast(1)
    }
}
