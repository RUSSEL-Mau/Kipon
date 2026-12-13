package com.kipon.app.data.ai

import java.util.Locale

data class KnowledgeEntry(
    val id: String,
    val category: String,
    val title: String,
    val keywords: List<String>,
    val content: String
)

/**
 * Curated on-device RAG knowledge base ported & expanded from Kipon's assistantDataset.
 * Automatically retrieves the most relevant entries (with multilingual synonym expansion)
 * to ground Gemini AI replies and power rich offline fallback answers.
 */
object KiponKnowledgeBase {

    private val entries: List<KnowledgeEntry> = listOf(
        // ==================== KIPON ANDROID APP FEATURES ====================
        KnowledgeEntry(
            id = "feat-overview-dial",
            category = "app-feature",
            title = "Home Screen & 60-Tick Safe-to-Spend Vault Dial",
            keywords = listOf(
                "home", "overview", "dial", "vault", "ring", "circle", "safe to spend",
                "safe today", "negative", "over cap", "ticks", "progress bar", "protected"
            ),
            content = "The Home screen features: (1) an automatic Seasonal Hero Banner with animated Canvas artwork (Christmas Santa sleigh & tree, Spring sakura & butterfly, Summer sun/waves, Autumn pumpkin/leaves, Winter aurora/snowflakes), (2) Quick Everyday Tap one-tap expense presets, (3) the 240dp Safe-to-Spend Vault 60-tick radial dial showing exact money safe to spend today while bills and savings stay protected, (4) Daily burn rate & Friends owe you metric cards, (5) the interactive 7-Day Spending Rhythm bar chart, and (6) Recent Activity with category filters."
        ),
        KnowledgeEntry(
            id = "feat-math-engine",
            category = "app-feature",
            title = "Exact Kipon Budget Formulas & Strategy Algorithms",
            keywords = listOf(
                "formula", "calculate", "calculation", "math", "net allowance", "auto-balance",
                "fixed daily", "save for weekends", "weekend", "algorithm", "daily target",
                "remaining days", "strategy"
            ),
            content = "Kipon computes Net Usable Allowance = Starting Allowance - Fixed Bills - Savings Target. Remaining Cycle Net = Net Allowance - Total Spent This Cycle. Remaining Days = Cycle Days - Current Day + 1. Three Strategy Pattern modes: (1) Auto-Balance Daily: Daily Target = Available Start of Today / Remaining Days (underspending rolls forward; overspending trims remaining days evenly); (2) Fixed Daily Limit: Daily Target = Net Allowance / Cycle Days every day, keeping leftovers saved; (3) Save for Weekends: weights weekdays at 0.88x and Sat/Sun at 1.25x across remaining days for extra weekend room."
        ),
        KnowledgeEntry(
            id = "feat-logging-presets-scan",
            category = "app-feature",
            title = "Logging Expenses, Quick Presets & AI Receipt/Meal Scanner",
            keywords = listOf(
                "log", "spend", "expense", "add", "preset", "one-tap", "quick everyday tap",
                "category", "food", "commute", "bills", "school", "leisure", "record",
                "receipt", "scan", "scanner", "camera", "photo", "picture", "vision"
            ),
            content = "Log expenses via '+ Log Spend' inside the dial, 'Log' in Activity Ledger, or one-tap chips in Quick Everyday Tap. Categories are Food (Amber), Commute (Sky), Bills (Rose), School (Violet), and Leisure (Emerald). Inside Log Spend or Kipon AI > Receipt Scan, tap Camera or Gallery to scan a store receipt or meal photo: Kipon fixes EXIF orientation, resizes to <=1280px JPEG, and uses Gemini Vision to auto-extract merchant/title, amount, category, notes, and budget advice."
        ),
        KnowledgeEntry(
            id = "feat-rhythm-activity-csv",
            category = "app-feature",
            title = "7-Day Spending Rhythm, Activity Ledger & CSV Export",
            keywords = listOf(
                "chart", "graph", "bar", "rhythm", "7-day", "cap line", "activity", "ledger",
                "history", "search", "sort", "newest", "highest", "edit", "delete", "csv",
                "export", "spreadsheet", "backup"
            ),
            content = "The 7-Day Spending Rhythm chart plots the last 7 days of spending against your dashed Daily Cap line — tap any bar to inspect that day's total and item count. Open the Activity tab to search transactions by keyword or note, filter by category, sort by Newest or Highest Amount, tap any row to edit, delete entries, or tap the Share/Export icon to export a CSV spreadsheet backup."
        ),
        KnowledgeEntry(
            id = "feat-splits",
            category = "app-feature",
            title = "Group Splits, IOUs & Payment Reminders",
            keywords = listOf(
                "split", "splits", "iou", "friend", "friends", "owe", "paid", "owed", "group",
                "copy", "messenger", "gcash", "headcount", "share", "hati", "ambag", "singil",
                "utang", "bayad", "tunga", "bahin"
            ),
            content = "Open the Splits tab and tap 'New Split'. Enter Bill Title, Total Paid, and comma-separated friend names. Keep 'Include myself in equal headcount split' checked when sharing equally. Tap any participant row to toggle between Owed and Paid (updating the progress bar and triggering observer alerts), or tap the Copy icon to copy a clean reminder for Messenger, GCash, or SMS."
        ),
        KnowledgeEntry(
            id = "feat-seasonal-theme-location",
            category = "app-feature",
            title = "Automatic 5-Season Themes, Location Picker & Light/Dark Mode",
            keywords = listOf(
                "season", "seasonal", "christmas", "santa", "spring", "summer", "autumn",
                "winter", "theme", "color", "palette", "dark mode", "light mode", "location",
                "city", "hemisphere", "mati", "sydney", "tokyo"
            ),
            content = "Kipon automatically derives its active visual theme from your live calendar date and selected city's latitude (hemisphere) — there is no manual season override. December worldwide is December Festive (Santa sleigh, twinkling tree, snowflakes); Northern Hemisphere uses Spring (Mar-May), Summer (Jun-Aug), Autumn (Sep-Nov), Winter (Jan-Feb), while Southern Hemisphere flips them. Change your city via the top-right Location pin or 'Change Location' on the hero banner, and toggle Light/Dark mode via the sun/moon icon."
        ),
        KnowledgeEntry(
            id = "feat-settings-ai-security",
            category = "app-feature",
            title = "Settings, Currencies, Observer Alerts, Local Persistence & Gemini API Security",
            keywords = listOf(
                "settings", "currency", "currencies", "php", "usd", "alert", "observer",
                "chime", "sms", "banner", "room", "sqlite", "datastore", "offline", "demo mode",
                "api key", "gemini", "security", "privacy", "local", "reset"
            ),
            content = "Settings is organized into 3 tabs: (1) Budget — 13+ currencies (PHP, USD, CAD, AUD, SGD, EUR, GBP, JPY, KRW, etc.), Starting Allowance, Fixed Bills, Savings Goal, Cycle Day/Days, Daily Limit Strategy selector, and Reset Demo Data; (2) Presets — add/remove One-Tap Presets, choose Notification Channel (In-App Banner, Audio Chime, SMS Digest), toggle Observer Monitors (Daily Limit Warning, Daily Spend Confirmation, Group Split Reminder), and inspect Recent Alerts; (3) Account & AI — manage your on-device Gemini API key, Test API connection, toggle Offline Demo Mode, switch Light/Dark Mode, and update Location. All user data persists locally in Room SQLite and DataStore Preferences."
        ),
        KnowledgeEntry(
            id = "feat-architecture-itmsd",
            category = "app-feature",
            title = "Kipon Native Android Architecture & ITMSD-1 Design Patterns",
            keywords = listOf(
                "architecture", "mvvm", "kotlin", "compose", "jetpack", "strategy", "observer",
                "pattern", "patterns", "itmsd", "dorsu", "defense", "project", "room", "okhttp"
            ),
            content = "Kipon is built natively in Kotlin + Jetpack Compose (Material 3, minSdk 26, compileSdk 35) using MVVM (KiponViewModel + KiponRepository + Room SQLite + DataStore Preferences). It applies the Strategy Pattern (interchangeable daily limit algorithms and notification channels) and Observer Pattern (BudgetEngine alert observers), and integrates Google Gemini API across Track A (Kipon AI Copilot chat), Track B (Multimodal Vision receipt/meal scanner with EXIF/1280px optimization), and Track C (Embedded Process AI Smart Cycle Brief structured JSON cards)."
        ),

        // ==================== PHILIPPINES, MATI / DAVAO & GLOBAL PRICING ====================
        KnowledgeEntry(
            id = "price-ph-fuel-commute",
            category = "pricing-ph",
            title = "Philippines & Mati/Davao Fuel, LPG & Commute Fares",
            keywords = listOf(
                "gas", "gasoline", "diesel", "fuel", "petrol", "lpg", "gasul", "philippines",
                "manila", "davao", "mati", "dorsu", "cebu", "jeep", "jeepney", "tricycle",
                "fare", "commute", "bus", "mrt", "lrt", "grab", "angkas", "pamasahe", "plete",
                "gasolina"
            ),
            content = "Typical Philippines reference ranges (vary weekly by Tuesday oil price adjustments and city): Regular Gasoline (RON 91) ~₱54–₱66/L; Premium Gasoline (RON 95+) ~₱58–₱72/L; Diesel ~₱50–₱62/L; 11kg Household LPG tank ~₱900–₱1,100. Commute fares: Traditional Jeepney minimum ~₱13 (student/PWD/senior 20% discount applies), Modern Jeepney ~₱15, Tricycle / pedicab ~₱15–₱50+ depending on distance (Mati town/campus rides commonly ₱15–₱35), City/Provincial Bus ~₱15–₱60+ (Mati–Davao van/bus ~₱300–₱450), MRT/LRT ~₱13–₱35, Angkas/Move It short ride ~₱50–₱120."
        ),
        KnowledgeEntry(
            id = "price-ph-utilities",
            category = "pricing-ph",
            title = "Philippines Electricity (Meralco / DORECO / Davao Light), Water & Internet",
            keywords = listOf(
                "electricity", "electric", "power", "kwh", "meralco", "davao light", "doreco",
                "veco", "bill", "utility", "utilities", "water", "internet", "wifi", "fiber",
                "load", "data", "promo", "kuryente", "tubig", "bayarin", "ilaw"
            ),
            content = "Typical Philippines utility reference ranges: Metro Manila Meralco residential ~₱11.50–₱13.50/kWh; Mindanao utilities (Davao Light, DORECO, electric co-ops) ~₱8.50–₱12.00/kWh depending on monthly generation charges. Student boarding room with fan/laptop/lights ~₱500–₱1,500/month; regular aircon use ~₱2,500–₱5,000+/month. Water ~₱150–₱450/month (5-gal purified refill ~₱25–₱35). Home fiber internet ~₱1,299–₱1,699/month; prepaid student data promos ~₱50–₱99/week."
        ),
        KnowledgeEntry(
            id = "price-ph-food-groceries-rent",
            category = "pricing-ph",
            title = "Philippines Student Meals, Groceries, Printing & Boarding House Costs",
            keywords = listOf(
                "food", "meal", "lunch", "dinner", "breakfast", "snacks", "carinderia",
                "karinderya", "canteen", "jollibee", "mcdo", "coffee", "milk tea", "print",
                "printing", "photocopy", "grocery", "groceries", "rice", "bigas", "bugas",
                "egg", "chicken", "pork", "laundry", "rent", "dorm", "boarding", "bedspace",
                "pagkain", "baon", "kape", "merienda", "kaon", "ulam", "upa"
            ),
            content = "Typical Philippines student daily benchmarks: Carinderia / campus canteen rice + viand ~₱65–₱120; Fast food meal ~₱110–₱190; Brewed/3-in-1 coffee ~₱15–₱60, cafe iced coffee or milk tea ~₱55–₱160; Bottled water ~₱15–₱25; Printing ~₱2–₱5/page B&W, ₱8–₱15/page color. Groceries: Rice ~₱45–₱60/kg; Eggs ~₱8–₱11/pc (₱240–₱320/tray); Chicken ~₱190–₱240/kg; Pork ~₱320–₱400/kg; Laundry ~₱150–₱220 per load. Housing: Shared bedspace/dorm ~₱2,000–₱5,500/mo; Solo room ~₱4,500–₱8,500/mo."
        ),
        KnowledgeEntry(
            id = "price-global-fx",
            category = "pricing-global",
            title = "Global Living Costs & Currency Exchange Reference Table",
            keywords = listOf(
                "exchange", "rate", "convert", "conversion", "dollar", "usd", "cad", "aud",
                "sgd", "eur", "euro", "gbp", "pound", "jpy", "yen", "krw", "won", "inr",
                "thb", "myr", "aed", "peso", "forex", "palitan", "dolyar", "canada", "usa",
                "japan", "korea", "singapore", "australia", "uk", "dubai", "travel"
            ),
            content = "Approximate FX reference ranges (verify live mid-market rate in Wise/GCash/bank): 1 USD ≈ ₱55–₱59 | CA$1.35–$1.43 | A$1.50–$1.58 | S$1.32–$1.36 | €0.90–€0.95 | £0.77–£0.81 | ¥145–¥158 | ₩1,330–₩1,440. Against PHP: 1 CAD ≈ ₱40–₱43; 1 AUD ≈ ₱36–₱39; 1 SGD ≈ ₱41–₱44; 1 EUR ≈ ₱60–₱64; 1 GBP ≈ ₱70–₱75; 100 JPY ≈ ₱36–₱40. Casual daily spend abroad (food + transit): US ~$25–$55, Canada CA$30–$60, Singapore S$18–$40, Japan ¥2,000–¥4,500, Australia A$28–$55."
        ),

        // ==================== FINANCIAL COACHING & PRACTICAL FRAMEWORKS ====================
        KnowledgeEntry(
            id = "coach-negative-affordability",
            category = "budget-coach",
            title = "Purchase Decisions, Negative Safe-to-Spend & Cost-Per-Use Framework",
            keywords = listOf(
                "afford", "buy", "worth it", "should i", "treat", "impulse", "kasya", "kaya ba",
                "pwede ba", "bilhin", "negative", "zero", "over cap", "kulang", "ubos", "stretch"
            ),
            content = "Smart purchase framework: (1) Immediate Fit — compare item cost to Safe-to-Spend Today minus remaining meals/fares needed today; (2) Cycle Impact — compute Price / Daily Target to see how many days of allowance it uses; (3) Cost-Per-Use — divide price by times used over 6 months; (4) 48-Hour Cooling Rule for wants above 50% of daily target. If Safe-to-Spend turns negative: verify Starting Allowance > Bills + Savings in Settings, check Cycle Day, remove duplicate Activity entries, or collect pending Group Splits."
        ),
        KnowledgeEntry(
            id = "coach-debt-savings-ewallet",
            category = "budget-coach",
            title = "Savings Rules (50/30/20), Emergency Fund, Debt Payoff & E-Wallet Fees",
            keywords = listOf(
                "save", "saving", "savings", "tipid", "ipon", "emergency fund", "50 30 20",
                "salary", "paycheck", "debt", "loan", "spaylater", "gloan", "ggives", "bnpl",
                "credit card", "snowball", "avalanche", "gcash", "maya", "instapay", "pesonet",
                "fee", "fees", "atm", "delivery", "grabfood", "foodpanda"
            ),
            content = "Allocation rules: 50/30/20 (50% Needs, 30% Wants, 20% Savings/Debt) or Tight Student 60/20/20 (60% Essentials, 20% Flexible Daily Spend, 20% Protected Savings). Emergency fund ladder: Starter buffer = 2 weeks of essentials -> 1 month -> 3–6 months. Debt/BNPL (SPayLater/GLoan/credit cards): Avalanche pays highest interest first (cheapest); Snowball pays smallest balance first (fastest momentum) — always list recurring installments under Bills to Set Aside. Micro-leak fixes: batch GCash/Maya cash-ins to avoid ₱10–₱15 InstaPay / 1–2% OTC fees, bring a tumbler, and limit food delivery markups (+35% to +60%)."
        ),
        KnowledgeEntry(
            id = "coach-split-reminders-events",
            category = "budget-coach",
            title = "Polite Split Reminders & Trip / Event Budget Planning",
            keywords = listOf(
                "remind", "reminder", "template", "collect", "singil", "polite", "trip",
                "vacation", "outing", "dahican", "beach", "itinerary", "event", "birthday", "party"
            ),
            content = "Friendly split reminder template: 'Hey guys! Sharing the breakdown for [Bill Title] — each share is [Amount]. Feel free to send via GCash/cash whenever you're free. Thanks!' For trips/outings (like a Dahican beach trip or group celebration): allocate 25–35% Transport, 25–35% Food & Drinks, 20–35% Lodging/Venue/Gear, and 10–15% Contingency Buffer, then track shared receipts in Kipon Splits."
        )
    )

    private val multilingualSynonyms: List<Pair<Regex, String>> = listOf(
        Regex("(gasolina|petrol|essence|benzin|ガソリン|휘발유|油价)", RegexOption.IGNORE_CASE) to "gasoline fuel",
        Regex("(kuryente|electricidad|électricité|電気代|전기요금|电费)", RegexOption.IGNORE_CASE) to "electricity kwh utility",
        Regex("(pamasahe|plete|pasaje|運賃|교통비|车费)", RegexOption.IGNORE_CASE) to "fare commute jeepney",
        Regex("(hati|hatiin|tunga|bahin|dividir|partager|割り勘|더치페이)", RegexOption.IGNORE_CASE) to "split splits iou friend",
        Regex("(badyet|gastos|gasto|baon|sweldo|ipon|presupuesto|ahorro|予算|예산|预算)", RegexOption.IGNORE_CASE) to "allowance budget savings safe to spend",
        Regex("(palitan|pera|moneda|為替|환율|汇率)", RegexOption.IGNORE_CASE) to "currency exchange rate",
        Regex("(pagkain|kaon|ulam|bigas|bugas|comida|食べ物|음식|食物)", RegexOption.IGNORE_CASE) to "food meal groceries rice",
        Regex("(utang|bayad|préstamo|deuda|借金|빚|贷款)", RegexOption.IGNORE_CASE) to "debt loan installment",
        Regex("(paano|unsaon|cómo|como|comment|wie|どうやって|어떻게|怎么)", RegexOption.IGNORE_CASE) to "how to use guide settings"
    )

    private val stopwords = setOf(
        "the", "and", "for", "are", "but", "not", "you", "all", "can", "had", "her", "was",
        "one", "our", "out", "has", "his", "how", "new", "now", "old", "see", "two", "way",
        "who", "did", "get", "may", "day", "too", "use", "with", "that", "this", "from",
        "have", "what", "when", "where", "which", "about", "into", "your", "ang", "mga",
        "sa", "ng", "na", "ba", "ko", "mo", "po", "si", "ni", "ug", "og", "kay"
    )

    /**
     * Retrieves the top-K most relevant curated knowledge entries for a user question.
     */
    fun retrieveRelevant(question: String, maxResults: Int = 4): List<KnowledgeEntry> {
        val rawLower = question.lowercase(Locale.getDefault())
        val expanded = buildString {
            append(rawLower)
            for ((regex, syn) in multilingualSynonyms) {
                if (regex.containsMatchIn(rawLower)) {
                    append(' ')
                    append(syn)
                }
            }
        }

        val tokens = expanded
            .split(Regex("""[^\p{L}\p{N}-]+"""))
            .filter { it.length >= 2 && it !in stopwords }
            .toSet()

        if (tokens.isEmpty()) return emptyList()

        return entries
            .map { entry ->
                var score = 0
                for (kw in entry.keywords) {
                    if (expanded.contains(kw)) {
                        score += if (kw.contains(' ')) 4 else 2
                    } else if (tokens.any { t -> kw.contains(t) || t.contains(kw) }) {
                        score += 1
                    }
                }
                if (tokens.any { entry.title.lowercase(Locale.getDefault()).contains(it) }) {
                    score += 2
                }
                entry to score
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(maxResults)
            .map { it.first }
    }
}
