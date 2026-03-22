package com.example.lawconnect_v0

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object PendingVerification : Screen("pending_verification")
    object ClientDashboard : Screen("client_dashboard")
    object LawyerDashboard : Screen("lawyer_dashboard")
    object StudentDashboard : Screen("student_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
    object LawyerDiscovery : Screen("lawyer_discovery")
    object CaseDetail : Screen("case_detail/{caseId}") {
        fun createRoute(caseId: Int) = "case_detail/$caseId"
    }
    object CaseLeads : Screen("case_leads/{caseId}") {
        fun createRoute(caseId: Int) = "case_leads/$caseId"
    }
    object Profile : Screen("profile/{userId}") {
        fun createRoute(userId: Int) = "profile/$userId"
    }
    object EditProfile : Screen("edit_profile")
}
