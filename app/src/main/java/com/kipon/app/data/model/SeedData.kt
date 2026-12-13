package com.kipon.app.data.model

import java.util.Calendar

object SeedData {

    private fun daysAgoAt(daysBack: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysBack)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    val DEFAULT_LOCATION = UserLocation(
        countryCode = "PH",
        countryName = "Philippines",
        stateName = "Davao Oriental",
        cityName = "Mati",
        latitude = 6.9551,
        longitude = 126.2166
    )

    val DEFAULT_CYCLE = BudgetCycle(
        currencySymbol = "₱",
        totalAllowance = 3500.0,
        fixedBills = 600.0,
        savingsTarget = 500.0,
        cycleDays = 7,
        currentDayIndex = 5,
        strategyId = BudgetStrategyId.BALANCED,
        notificationChannel = NotificationChannelId.IN_APP,
        subscribedObservers = setOf(
            ObserverId.CAP_GUARD,
            ObserverId.SAVINGS_MILESTONE,
            ObserverId.SPLIT_ACTIVITY
        )
    )

    val DEFAULT_PRESETS = listOf(
        QuickPreset("pre-1", "Jeepney Fare", 15.0, ExpenseCategory.COMMUTE),
        QuickPreset("pre-2", "Campus Lunch", 85.0, ExpenseCategory.FOOD),
        QuickPreset("pre-3", "Iced Coffee", 65.0, ExpenseCategory.FOOD),
        QuickPreset("pre-4", "Mobile Data", 50.0, ExpenseCategory.BILLS)
    )

    fun defaultExpenses(): List<ExpenseEntry> = listOf(
        ExpenseEntry(
            id = "exp-1",
            title = "Morning Tricycle & Jeepney",
            amount = 32.0,
            category = ExpenseCategory.COMMUTE,
            timestampMillis = daysAgoAt(0, 7, 45),
            note = "To DOrSU main campus"
        ),
        ExpenseEntry(
            id = "exp-2",
            title = "Chicken Sisig Rice Meal",
            amount = 95.0,
            category = ExpenseCategory.FOOD,
            timestampMillis = daysAgoAt(0, 12, 15),
            note = "Canteen lunch"
        ),
        ExpenseEntry(
            id = "exp-3",
            title = "Lab Documentation Printing",
            amount = 48.0,
            category = ExpenseCategory.SCHOOL,
            timestampMillis = daysAgoAt(1, 15, 20),
            note = "ITMSD-1 handouts"
        ),
        ExpenseEntry(
            id = "exp-4",
            title = "Iced Americano",
            amount = 75.0,
            category = ExpenseCategory.FOOD,
            timestampMillis = daysAgoAt(1, 13, 10)
        ),
        ExpenseEntry(
            id = "exp-5",
            title = "Commute Roundtrip",
            amount = 35.0,
            category = ExpenseCategory.COMMUTE,
            timestampMillis = daysAgoAt(2, 18, 5)
        ),
        ExpenseEntry(
            id = "exp-6",
            title = "Dinner & Bottled Water",
            amount = 140.0,
            category = ExpenseCategory.FOOD,
            timestampMillis = daysAgoAt(2, 19, 30)
        ),
        ExpenseEntry(
            id = "exp-7",
            title = "Prepaid Data Promo",
            amount = 99.0,
            category = ExpenseCategory.BILLS,
            timestampMillis = daysAgoAt(3, 9, 0),
            note = "7-day mobile dev testing data"
        ),
        ExpenseEntry(
            id = "exp-8",
            title = "Milk Tea Break",
            amount = 110.0,
            category = ExpenseCategory.LEISURE,
            timestampMillis = daysAgoAt(3, 16, 40)
        ),
        ExpenseEntry(
            id = "exp-9",
            title = "Canteen Breakfast & Fare",
            amount = 105.0,
            category = ExpenseCategory.FOOD,
            timestampMillis = daysAgoAt(4, 8, 25)
        ),
        ExpenseEntry(
            id = "exp-10",
            title = "USB-C Adapter Share",
            amount = 180.0,
            category = ExpenseCategory.SCHOOL,
            timestampMillis = daysAgoAt(4, 14, 15)
        )
    )

    fun defaultSplits(): List<SplitBill> = listOf(
        SplitBill(
            id = "spl-1",
            title = "ITMSD-1 Project Print & Binding",
            totalAmount = 300.0,
            paidByMe = true,
            createdAtMillis = daysAgoAt(1, 16, 0),
            participants = listOf(
                SplitParticipant("p-1", "Mark Kevin", 75.0, true),
                SplitParticipant("p-2", "Christopher", 75.0, false),
                SplitParticipant("p-3", "Steven", 75.0, false),
                SplitParticipant("p-4", "Angela Kate", 75.0, true)
            )
        ),
        SplitBill(
            id = "spl-2",
            title = "Post-Lab Halo-Halo & Snacks",
            totalAmount = 420.0,
            paidByMe = true,
            createdAtMillis = daysAgoAt(2, 17, 30),
            participants = listOf(
                SplitParticipant("p-5", "Mark Kevin", 140.0, false),
                SplitParticipant("p-6", "Steven", 140.0, true)
            )
        )
    )

    fun defaultAlerts(): List<BudgetAlertLog> = listOf(
        BudgetAlertLog(
            id = "log-seed-1",
            timestampMillis = daysAgoAt(0, 12, 16),
            level = AlertLevel.INFO,
            channelName = "In-App Banner",
            observerName = "Daily Spend Confirmation",
            message = "Logged Chicken Sisig Rice Meal (₱95.00). Daily budget remains healthy."
        )
    )

    fun defaultWelcomeMessage(): ChatMessage = ChatMessage(
        id = "welcome-1",
        isUser = false,
        text = "Hey! Ask me anything — check if a purchase fits your daily limit, review your splits, look up prices, or get help with school & everyday questions.",
        timestampMillis = System.currentTimeMillis()
    )

    fun defaultSaverSpots(): List<SaverSpot> = listOf(
        SaverSpot(
            id = "spot-1",
            title = "Ate Meling's Student Karinderya",
            category = SpotCategory.FOOD,
            locationLabel = "Near DOrSU Main Gate, Guang-guang, Mati",
            latitude = 6.9328,
            longitude = 126.2530,
            usualPrice = 110.0,
            spotPrice = 65.0,
            tips = "Full rice + ulam + free sabaw & cold water. Go before 12:15 PM for fresh chicken pastel.",
            authorName = "Russel M.",
            isVerifiedDeal = true,
            helpfulCount = 24,
            createdAtMillis = daysAgoAt(1, 11, 30)
        ),
        SaverSpot(
            id = "spot-2",
            title = "RapidPrint & Student Photocopy Hub",
            category = SpotCategory.SCHOOL,
            locationLabel = "Rizal St. cor. Martinez, Mati City",
            latitude = 6.9562,
            longitude = 126.2181,
            usualPrice = 5.0,
            spotPrice = 2.0,
            tips = "₱2/page B&W print when printing 10+ pages, ₱1.50 photocopy. Bring USB or send via Messenger.",
            authorName = "Angela K.",
            isVerifiedDeal = true,
            helpfulCount = 19,
            createdAtMillis = daysAgoAt(2, 14, 15)
        ),
        SaverSpot(
            id = "spot-3",
            title = "Baywalk Sunset Empanada & Grill",
            category = SpotCategory.FOOD,
            locationLabel = "Mati Coastal Baywalk Promenade",
            latitude = 6.9508,
            longitude = 126.2155,
            usualPrice = 120.0,
            spotPrice = 70.0,
            tips = "Super filling merienda or budget dinner by the sea. Two empanadas + iced buko for ₱70.",
            authorName = "Mark Kevin",
            isVerifiedDeal = true,
            helpfulCount = 15,
            createdAtMillis = daysAgoAt(3, 17, 45)
        ),
        SaverSpot(
            id = "spot-4",
            title = "Mati Public Market Veggie & Egg Strip",
            category = SpotCategory.GROCERIES,
            locationLabel = "Mati City Public Market, Central",
            latitude = 6.9574,
            longitude = 126.2142,
            usualPrice = 150.0,
            spotPrice = 95.0,
            tips = "Early morning (6–8 AM) gulay packs and medium eggs are ₱40–₱55 cheaper than mini-marts.",
            authorName = "Steven P.",
            isVerifiedDeal = false,
            helpfulCount = 11,
            createdAtMillis = daysAgoAt(4, 7, 20)
        ),
        SaverSpot(
            id = "spot-5",
            title = "Shared Multicab Student Ride Stop",
            category = SpotCategory.COMMUTE,
            locationLabel = "Mati Terminal -> DOrSU / Dahican Rd",
            latitude = 6.9482,
            longitude = 126.2248,
            usualPrice = 40.0,
            spotPrice = 15.0,
            tips = "Regular shared multicab with 20% student ID discount instead of solo special tricycle fare.",
            authorName = "Christopher",
            isVerifiedDeal = true,
            helpfulCount = 17,
            createdAtMillis = daysAgoAt(5, 8, 10)
        )
    )

    fun defaultSpotComments(): List<SpotComment> = listOf(
        SpotComment(
            id = "cmt-1",
            spotId = "spot-1",
            authorUserId = "usr-admin-russel",
            authorName = "Russel Toroctocon",
            authorIsAdmin = true,
            text = "Verified this week! Their ₱65 student combo still comes with free hot sabaw.",
            createdAtMillis = daysAgoAt(1, 12, 40)
        ),
        SpotComment(
            id = "cmt-2",
            spotId = "spot-1",
            authorUserId = "usr-demo-student",
            authorName = "Demo Student",
            authorIsAdmin = false,
            text = "Tip: arrive around 11:45 AM before the lunch rush so the chicken pastel isn't sold out.",
            createdAtMillis = daysAgoAt(0, 11, 50)
        ),
        SpotComment(
            id = "cmt-3",
            spotId = "spot-2",
            authorUserId = "usr-admin-russel",
            authorName = "Russel Toroctocon",
            authorIsAdmin = true,
            text = "Lifesaver during finals week—super fast bulk printing for capstone papers.",
            createdAtMillis = daysAgoAt(2, 16, 10)
        )
    )

    val SUPPORTED_CURRENCIES = listOf(
        CurrencyOption("PHP", "₱", "PHP (₱) — Philippine Peso"),
        CurrencyOption("USD", "$", "USD ($) — US Dollar"),
        CurrencyOption("CAD", "CA$", "CAD (CA$) — Canadian Dollar"),
        CurrencyOption("AUD", "A$", "AUD (A$) — Australian Dollar"),
        CurrencyOption("SGD", "S$", "SGD (S$) — Singapore Dollar"),
        CurrencyOption("EUR", "€", "EUR (€) — Euro"),
        CurrencyOption("GBP", "£", "GBP (£) — British Pound"),
        CurrencyOption("JPY", "¥", "JPY (¥) — Japanese Yen"),
        CurrencyOption("KRW", "₩", "KRW (₩) — South Korean Won"),
        CurrencyOption("INR", "₹", "INR (₹) — Indian Rupee"),
        CurrencyOption("THB", "฿", "THB (฿) — Thai Baht"),
        CurrencyOption("MYR", "RM", "MYR (RM) — Malaysian Ringgit"),
        CurrencyOption("IDR", "Rp", "IDR (Rp) — Indonesian Rupiah")
    )

    val WORLD_LOCATIONS = listOf(
        // Philippines
        UserLocation("PH", "Philippines", "Davao Oriental", "Mati", 6.9551, 126.2166),
        UserLocation("PH", "Philippines", "Davao del Sur", "Davao City", 7.1907, 125.4553),
        UserLocation("PH", "Philippines", "Metro Manila", "Manila", 14.5995, 120.9842),
        UserLocation("PH", "Philippines", "Metro Manila", "Quezon City", 14.6760, 121.0437),
        UserLocation("PH", "Philippines", "Cebu", "Cebu City", 10.3157, 123.8854),
        UserLocation("PH", "Philippines", "Benguet", "Baguio", 16.4023, 120.5960),
        UserLocation("PH", "Philippines", "Iloilo", "Iloilo City", 10.7202, 122.5621),
        UserLocation("PH", "Philippines", "Misamis Oriental", "Cagayan de Oro", 8.4542, 124.6319),
        // Asia (Northern)
        UserLocation("JP", "Japan", "Tokyo", "Tokyo", 35.6762, 139.6503),
        UserLocation("JP", "Japan", "Kyoto", "Kyoto", 35.0116, 135.7681),
        UserLocation("KR", "South Korea", "Seoul", "Seoul", 37.5665, 126.9780),
        UserLocation("SG", "Singapore", "Central Singapore", "Singapore", 1.3521, 103.8198),
        UserLocation("TH", "Thailand", "Bangkok", "Bangkok", 13.7563, 100.5018),
        UserLocation("MY", "Malaysia", "Kuala Lumpur", "Kuala Lumpur", 3.1390, 101.6869),
        UserLocation("TW", "Taiwan", "Taipei", "Taipei", 25.0330, 121.5654),
        UserLocation("IN", "India", "Maharashtra", "Mumbai", 19.0760, 72.8777),
        UserLocation("AE", "United Arab Emirates", "Dubai", "Dubai", 25.2048, 55.2708),
        // North America (Northern)
        UserLocation("US", "United States", "New York", "New York City", 40.7128, -74.0060),
        UserLocation("US", "United States", "California", "Los Angeles", 34.0522, -118.2437),
        UserLocation("US", "United States", "California", "San Francisco", 37.7749, -122.4194),
        UserLocation("US", "United States", "Illinois", "Chicago", 41.8781, -87.6298),
        UserLocation("CA", "Canada", "Ontario", "Toronto", 43.6532, -79.3832),
        UserLocation("CA", "Canada", "British Columbia", "Vancouver", 49.2827, -123.1207),
        // Europe (Northern)
        UserLocation("GB", "United Kingdom", "England", "London", 51.5072, -0.1276),
        UserLocation("FR", "France", "Île-de-France", "Paris", 48.8566, 2.3522),
        UserLocation("DE", "Germany", "Berlin", "Berlin", 52.5200, 13.4050),
        UserLocation("ES", "Spain", "Madrid", "Madrid", 40.4168, -3.7038),
        UserLocation("NO", "Norway", "Troms", "Tromsø", 69.6492, 18.9553),
        // Southern Hemisphere (flipped seasons!)
        UserLocation("AU", "Australia", "New South Wales", "Sydney", -33.8688, 151.2093),
        UserLocation("AU", "Australia", "Victoria", "Melbourne", -37.8136, 144.9631),
        UserLocation("AU", "Australia", "Queensland", "Brisbane", -27.4705, 153.0260),
        UserLocation("NZ", "New Zealand", "Auckland", "Auckland", -36.8485, 174.7633),
        UserLocation("NZ", "New Zealand", "Canterbury", "Christchurch", -43.5321, 172.6362),
        UserLocation("BR", "Brazil", "São Paulo", "São Paulo", -23.5505, -46.6333),
        UserLocation("BR", "Brazil", "Rio de Janeiro", "Rio de Janeiro", -22.9068, -43.1729),
        UserLocation("AR", "Argentina", "Buenos Aires", "Buenos Aires", -34.6037, -58.3816),
        UserLocation("CL", "Chile", "Santiago Metropolitan", "Santiago", -33.4489, -70.6693),
        UserLocation("ZA", "South Africa", "Gauteng", "Johannesburg", -26.2041, 28.0473),
        UserLocation("ZA", "South Africa", "Western Cape", "Cape Town", -33.9249, 18.4241),
        UserLocation("ID", "Indonesia", "Jakarta", "Jakarta", -6.2088, 106.8456)
    )
}
