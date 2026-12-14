package com.example.ui.info

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val PrimaryBurgundy = Color(0xFF7B1938)
val DarkBurgundy = Color(0xFF4A0E24)
val AccentGold = Color(0xFFD4A017)
val BrightGold = Color(0xFFF4C842)
val SoftGoldBg = Color(0xFFFFF9E6)
val GlassCardBg = Color(0xF7FFFDF6)
val BorderLight = Color(0x60EAE4D9)
val TextDark = Color(0xFF1C1819)
val TextMuted = Color(0xFF6E676A)

data class InfoTabItem(
    val title: String,
    val icon: ImageVector
)

val tabsList = listOf(
    InfoTabItem("অ্যাপ সম্পর্কে", Icons.Default.Info),
    InfoTabItem("সহায়তা ও FAQ", Icons.Default.QuestionMark),
    InfoTabItem("প্রাইভেসি পলিসি", Icons.Default.Shield),
    InfoTabItem("শর্তাবলী", Icons.Default.Lock)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    initialTab: Int = 0,
    onBackClick: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(initialTab.coerceIn(0, tabsList.size - 1)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Notora",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 18.sp
                            )
                        )
                        Text(
                            text = tabsList[selectedTabIndex].title,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = BrightGold,
                                fontSize = 12.sp
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBurgundy
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Elegant Horizontal Navigation Tab Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryBurgundy.copy(alpha = 0.04f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(tabsList) { index, tab ->
                    val isSelected = selectedTabIndex == index
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedTabIndex = index },
                        color = if (isSelected) PrimaryBurgundy else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) AccentGold else BorderLight
                        ),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = if (isSelected) 3.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (isSelected) BrightGold else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextDark,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (selectedTabIndex) {
                    0 -> AboutAppTab()
                    1 -> HelpFaqTab()
                    2 -> PrivacyPolicyTab()
                    3 -> TermsOfServiceTab()
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. অ্যাপ সম্পর্কে (About Tab)
// -------------------------------------------------------------
@Composable
fun AboutAppTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Identity Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, AccentGold.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(SoftGoldBg, Color(0xFFF3E8FF))
                                )
                            )
                            .border(2.dp, AccentGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.notora_app_icon_1797102576281),
                            contentDescription = "Notora Logo",
                            modifier = Modifier
                                .size(64.dp)
                                .padding(4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Notora",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBurgundy,
                            fontSize = 22.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        color = PrimaryBurgundy.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "সংস্করণ ২.৪.০ • শতভাগ অফলাইন ও নিরাপদ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PrimaryBurgundy,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "“সহজ, সুন্দর ও সুসংগঠিত ব্যক্তিগত নোট লেখার নির্ভরযোগ্য ঠিকানা”",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AccentGold,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Notora একটি সম্পূর্ণ আধুনিক, দ্রুত ও নির্ভরযোগ্য নোট লেখার প্ল্যাটফর্ম। দৈনন্দিন চিন্তা, কাজের তালিকা, পড়ার নোট, প্রয়োজনীয় তথ্য কিংবা যেকোনো ব্যক্তিগত ভাবনা গুছিয়ে রাখতে এটি আপনার সার্বক্ষণিক সঙ্গী। এটি আপনার প্রতিটি লেখাকে পরম যত্নে ও সম্পূর্ণ সুরক্ষায় সংরক্ষণ করে।",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            lineHeight = 21.sp,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }

        // Philosophy & Vision Card
        item {
            InfoSectionCard(
                title = "আমাদের মূল লক্ষ্য ও বৈশিষ্ট্য",
                icon = Icons.Default.Star
            ) {
                Text(
                    text = "ডিজিটাল যুগে মানুষের মন যখন হাজারো বিজ্ঞাপন ও কোলাহলে বিভ্রান্ত, তখন নোট লেখার জন্য প্রয়োজন একটি নিরিবিলি, শান্ত ও রুচিশীল অ্যাপ। Notora কোনো জটিল বা ভারী অ্যাপ নয়; এটি একটি সম্পূর্ণ ব্যক্তিগত ও সুরক্ষিত লেখার মাধ্যম।\n\nএখানে কোনো অনলাইন বিজ্ঞাপন নেই, ইন্টারনেট সংযোগের কোনো বাধ্যবাধকতা নেই এবং কোনো ট্র্যাকার নেই। আপনার প্রতিটি নোট কেবল আপনার ফোনেই সংরক্ষিত থাকে সম্পূর্ণ ব্যক্তিগত সুরক্ষায়।",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextDark,
                        lineHeight = 22.sp
                    )
                )
            }
        }

        // Special Features Grid Card
        item {
            InfoSectionCard(
                title = "অ্যাপের অনন্য সুবিধাসমূহ",
                icon = Icons.Default.CheckCircle
            ) {
                val features = listOf(
                    "২১+ সমৃদ্ধ বাংলা ফন্ট" to "বাসন্তী, মোহিনী, আত্মা, সোলাইমান, রূপসী সহ চিরায়ত ও আধুনিক বাংলা টাইপোগ্রাফির বিশাল সম্ভার।",
                    "উন্নত টেক্সট ফরম্যাটিং" to "বোল্ড, ইটালিক, আন্ডারলাইন, স্ট্রাইকথ্রু, সারিবদ্ধকরণ, অটো লাইনব্রেক, ফন্ট সাইজ এবং লাইন স্পেসিং নিয়ন্ত্রণ।",
                    "এইচএসভি (HSV) কালার প্যালেট" to "হুইল ড্র্যাগ করে নিজের পছন্দমতো শিরোনাম ও টেক্সটের জন্য যেকোনো রঙ নির্বাচন ও প্রিসেট সোয়াচ।",
                    "গোপন নোট (Hidden Vault)" to "পাসওয়ার্ড দিয়ে লক করে অতি সংবেদনশীল ব্যক্তিগত নোটগুলো সুরক্ষিত রাখুন।",
                    "অফলাইন ভেক্টর PDF এক্সপোর্ট" to "এক ক্লিকে আপনার যেকোনো নোট দিয়ে তৈরি করুন নান্দনিক মার্জিন, হেডার ও পেজ নম্বর সমৃদ্ধ ছাপার যোগ্য A4 সাইজ PDF নথি।",
                    "অফলাইন ফাইল ব্যাকআপ ও রিস্টোর" to "সম্পূর্ণ ডেটাবেস একক JSON ফাইলে মেমোরিতে সংরক্ষণ এবং যেকোনো সময় ফিরিয়ে আনার সম্পূর্ণ নিয়ন্ত্রণ।",
                    "রাজকীয় গ্লাস মরফিজম ডিজাইন" to "চোখের আরামদায়ক আলো-আঁধারির ডার্ক মোড এবং মার্জিত লাইট মোডের অপূর্ব সমন্বয়।"
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    features.forEach { (title, desc) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .offset(y = 6.dp)
                                    .clip(CircleShape)
                                    .background(AccentGold)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryBurgundy
                                    )
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        lineHeight = 19.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Literature Tribute & Developer Note
        item {
            InfoSectionCard(
                title = "সহজ ও আনন্দদায়ক নোটের অভিজ্ঞতা",
                icon = Icons.Default.Info
            ) {
                Text(
                    text = "সহজবোধ্য বাংলা ভাষা ও টাইপোগ্রাফিকে প্রযুক্তির সাথে সুন্দরভাবে মিলিয়ে একটি পরিচ্ছন্ন ইউজার এক্সপেরিয়েন্স দেওয়াই Notora-র প্রধান ব্রত। যেকোনো প্রয়োজন, ব্যক্তিগত কাজ, বা প্রাতিষ্ঠানিক নোট তৈরিতে Notora আপনার কাজকে করবে আরও সহজ ও সাবলীল।",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextDark,
                        lineHeight = 22.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "যোগাযোগ ও মতামত: tasibsarkar@gmail.com\nআন্তরিক শুভেচ্ছা সহ — টিম Notora।",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = PrimaryBurgundy,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 2. সহায়তা ও প্রশ্নোত্তর (Help & FAQ Tab)
// -------------------------------------------------------------
@Composable
fun HelpFaqTab() {
    val faqList = remember {
        listOf(
            "১. এই অ্যাপটি কি ইন্টারনেটের সাহায্য ছাড়াই ব্যবহার করা যাবে?" to
                    "হ্যাঁ, একেবারে শতভাগ! Notora একটি সম্পূর্ণ অফলাইন-ফার্স্ট অ্যাপ। অ্যাপের কোনো ফিচার—যেমন নোট তৈরি বা সম্পাদনা করা, ফন্ট পরিবর্তন, রঙ নির্বাচন, গোপন সিন্দুকে সংরক্ষণ, অথবা PDF এক্সপোর্ট—কোনোটির জন্যই ইন্টারনেট সংযোগের প্রয়োজন নেই। আপনি এয়ারপ্লেন মোডে থাকলেও অ্যাপের সকল সুবিধা স্বাভাবিকভাবে উপভোগ করতে পারবেন।",

            "২. আমার লেখা নোট কি ডেভেলপার বা অন্য কেউ দেখতে পাবে?" to
                    "কখনোই না! অ্যাপটিতে কোনো ধরণের সার্ভার, ট্র্যাকিং কোড, ক্লাউড কানেকশন বা ইন্টারনেট পারমিশন নেই। আপনার সমস্ত লেখা নোট, গ্রুপ ও পাসওয়ার্ড কেবল আপনার ডিভাইসের অভ্যন্তরীণ SQLite Room ডেটাবেসে অতি নিরাপদে সংরক্ষিত থাকে। আপনার সম্মতি ছাড়া আপনার ফোন থেকে এক বিন্দু ডেটাও বাইরে যাওয়ার কোনো প্রযুক্তিগত সুযোগ নেই।",

            "৩. গোপন সিন্দুক (Hidden Vault) কীভাবে কাজ করে?" to
                    "যেকোনো নোটের বিস্তারিত পৃষ্ঠায় গিয়ে অথবা এডিটরে 'লক' বা 'হাইড' আইকনে ক্লিক করে আপনি একটি ব্যক্তিগত ৪-সংখ্যার গোপন পিন কোড সেট করতে পারেন। লক করা নোটগুলো প্রধান হোম স্ক্রিন থেকে সম্পূর্ণ অদৃশ্য হয়ে যায় এবং শুধুমাত্র নেভিগেশন ড্রয়ারের 'গোপন সিন্দুক' অপশন থেকে সঠিক পিন কোড প্রদানের মাধ্যমে দেখা যায়।",

            "৪. পিন কোড ভুলে গেলে কি গোপন নোটগুলো ফিরে পাওয়া সম্ভব?" to
                    "আপনার সর্বোচ্চ সুরক্ষার স্বার্থে কোনো ক্লাউড সার্ভার বা অ্যাকাউন্ট রিকভারি রাখা হয়নি। তবে আপনি যদি সম্পূর্ণ ডেটা ব্যাকআপ নিয়ে রাখেন, তবে ব্যাকআপ ফাইলের সাহায্যে নোট পুনরুদ্ধার করতে পারবেন। তাই আপনার গোপন পাসওয়ার্ডটি মনে রাখা বা কোনো নিরাপদ স্থানে লিখে রাখা জরুরি।",

            "৫. পিডিএফ (PDF) এক্সপোর্ট কীভাবে কাজ করে এবং ফাইলটি কোথায় সংরক্ষিত হয়?" to
                    "নোট এডিটর স্ক্রিনের উপরের ডানদিকের থ্রি-ডট (⋮) মেনুতে ট্যাপ করে 'পিডিএফ হিসেবে সংরক্ষণ' অপশনটি বেছে নিন। আপনার ফোনের 'স্টোরেজ অ্যাক্সেস ফ্রেমওয়ার্ক' খুলবে এবং আপনি আপনার পছন্দসই ফোল্ডার (যেমন Downloads বা Documents) নির্বাচন করে সংরক্ষণ করতে পারবেন। আপনার নোটের নির্বাচিত বাংলা ফন্ট, টেক্সট সাইজ ও রঙিন শিরোনাম হুবহু প্রিন্ট-রেডি ফরম্যাটে সেভ হবে।",

            "৬. লেখার টেক্সট স্টাইল ও ফন্ট কীভাবে পরিবর্তন করব?" to
                    "এডিটরের নিচের ভাসমান পিল বারের 'Aa' বোতামে ক্লিক করলে টেক্সট ফরম্যাটিং ডায়ালগ খুলবে। সেখান থেকে বোল্ড, ইটালিক, আন্ডারলাইন, অ্যালাইনমেন্ট (বাম, মাঝ, ডান), ফন্ট সাইজ এবং লাইন স্পেসিং বদলাতে পারবেন। আর 'ফন্ট' বোতামে চাপ দিলে ২১টিরও বেশি শৈল্পিক বাংলা ফন্টের লাইভ প্রিভিউ দেখতে পাবেন এবং পছন্দের ফন্ট নির্বাচন করতে পারবেন।",

            "৭. ট্র্যাশ বিন (পুনরুদ্ধার ট্র্যাশ) থেকে নোট কীভাবে ফিরিয়ে আনব?" to
                    "ভুলবশত কোনো নোট মুছে ফেললে সেটি সরাসরি ডিলিট না হয়ে 'পুনরুদ্ধার ট্র্যাশ'-এ জমা থাকে। সাইড মেনু থেকে ট্র্যাশ বিনে গিয়ে সংশ্লিষ্ট নোটের 'রিস্টোর' আইকনে ক্লিক করলেই সেটি পুনরায় আপনার মূল নোট তালিকায় ফিরে আসবে।",

            "৮. আমি কীভাবে আমার সমস্ত নোটের ব্যাকআপ নেব?" to
                    "সাইড ড্রয়ার মেনু থেকে 'ডাটা ব্যাকআপ ও রিস্টোর' অপশনে ট্যাপ করুন। 'ব্যাকআপ নিন' চাপলে একটি .json ফাইল তৈরি হবে যা আপনি আপনার ফোনে, মেমোরি কার্ডে বা গুগল ড্রাইভে সেভ করে রাখতে পারেন। পরবর্তীতে নতুন ফোনে অ্যাপ ইনস্টল করে 'রিস্টোর করুন' অপশন দিয়ে নিমেষেই সব নোট ফিরিয়ে আনতে পারবেন।",

            "৯. ডার্ক মোড কীভাবে চালু বা বন্ধ করব?" to
                    "হোম স্ক্রিনের সাইড ড্রয়ার মেনু অথবা শীর্ষের থিম আইকনটিতে ক্লিক করলেই তৎক্ষণাৎ ডে (লাইট) ও নাইট (ডার্ক) মোডের মধ্যে পরিবর্তন ঘটবে। ডার্ক মোডে চোখের ক্লান্তি দূর করতে বিশেষ রাজকীয় পার্পল-ব্ল্যাক ও সোনালি রঙের ভারসাম্য রাখা হয়েছে।",

            "১০. কপিরাইট বা নোট চুরির কোনো ঝুঁকি আছে কি?" to
                    "কোনো ঝুঁকি নেই। আপনার লেখার সর্বেসর্বা মালিক আপনি নিজেই। অ্যাপের নির্মাতারা বা কোনো তৃতীয় পক্ষ আপনার লেখার কোনো অধিকার দাবি করে না। আপনার সৃষ্টিশীলতা সম্পূর্ণ নিরাপদ এবং অক্ষত।"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "সহায়তা কেন্দ্র ও সাধারণ প্রশ্নোত্তর",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBurgundy,
                            fontSize = 17.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "অ্যাপ ব্যবহারের যেকোনো প্রশ্ন বা সমস্যার দ্রুত সমাধান পেতে নিচের প্রাসঙ্গিক প্রশ্নের উপর স্পর্শ করুন।",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        itemsIndexed(faqList) { _, (question, answer) ->
            FaqAccordionItem(question = question, answer = answer)
        }
    }
}

@Composable
fun FaqAccordionItem(
    question: String,
    answer: String
) {
    var isExpanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f, label = "arrowRotation")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) SoftGoldBg else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isExpanded) AccentGold else BorderLight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isExpanded) PrimaryBurgundy else TextDark,
                        fontSize = 14.5.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(arrowRotation),
                    tint = if (isExpanded) PrimaryBurgundy else TextMuted
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = AccentGold.copy(alpha = 0.3f), thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextDark,
                            lineHeight = 21.sp,
                            fontSize = 13.5.sp
                        )
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 3. প্রাইভেসি পলিসি (Privacy Policy Tab)
// -------------------------------------------------------------
@Composable
fun PrivacyPolicyTab() {
    val privacySections = remember {
        listOf(
            "১. ভূমিকা ও গোপনীয়তার শপথ" to
                    "Notora ব্যবহারকারীদের ব্যক্তিগত গোপনীয়তা ও তথ্যের সুরক্ষাকে পরম নিষ্ঠার সাথে রক্ষা করতে প্রতিশ্রুতিবদ্ধ। এই নীতিমালার মাধ্যমে আমরা স্পষ্ট ঘোষণা করছি যে, আপনার রচিত যেকোনো লেখা, নোট বা তথ্যের উপর আমাদের কোনো নজরদারি বা সংগ্রহের অবকাশ নেই।",

            "২. ১০০% অফলাইন ও শূন্য ডেটা সংগ্রহ নীতি (Zero Data Collection)" to
                    "আমাদের অ্যাপ্লিকেশনটি সম্পূর্ণ অফলাইন আর্কিটেকচারে তৈরি। এতে কোনো অ্যানালিটিক্স টুল, ক্র্যাশ রিপোর্ট ট্র্যাকার, বিজ্ঞাপনদাতা এসডিকে বা ব্যাক-এন্ড সার্ভার যুক্ত নেই। আমরা আপনার নাম, ইমেইল, ফোন নম্বর, ডিভাইসের আইপি বা লোকেশন—কোনো ব্যক্তিগত তথ্যই সংগ্রহ, সঞ্চয় বা স্থানান্তর করি না।",

            "৩. ইন্টারনেট সংযোগ বর্জন (No INTERNET Permission)" to
                    "গুগল প্লে স্টোর ও অ্যান্ড্রয়েড সিস্টেমের সর্বোচ্চ নিরাপত্তা মানদণ্ড অনুসরণ করে আমাদের অ্যাপ্লিকেশনটির Manifest ফাইলে কোনো ইন্টারনেট পারমিশন (android.permission.INTERNET) রাখা হয়নি। ফলে আপনার অনুমতি ছাড়া অ্যাপ থেকে কোনো ডেটা ইন্টারনেটের মাধ্যমে আদান-প্রদান হওয়া প্রযুক্তিগতভাবেই অসম্ভব।",

            "৪. লোকাল স্টোরেজ ও এনক্রিপশন সুরক্ষা" to
                    "আপনার রচিত নোট, ব্যবহৃত ফন্ট পছন্দ ও ক্যাটাগরি কেবল আপনার ডিভাইসের অভ্যন্তরীণ সুরক্ষিত অ্যাপ ডিরেক্টরিতে SQLite Room ডেটাবেসে অবস্থান করে। অন্য কোনো সাধারণ অ্যাপ আপনার এই সংরক্ষিত নথিপত্র পড়তে বা তাতে হস্তক্ষেপ করতে পারবে না।",

            "৫. গোপন সিন্দুক ও পিন সুরক্ষার নিশ্চয়তা" to
                    "গোপন সিন্দুক (Hidden Vault) ফিচারে ব্যবহৃত পাসওয়ার্ড বা পিন কোডটি আপনার ডিভাইসের অভ্যন্তরীণ প্রেফারেন্সে সংরক্ষিত থাকে। আপনি পিন পরিবর্তন করতে পারবেন, কিন্তু ভুললে ক্লাউড রিকভারি সম্ভব নয়; যা নিশ্চিত করে তৃতীয় কোনো ব্যক্তি রিমোটলি আপনার লক ভাঙতে পারবে না।",

            "৬. ন্যূনতম সিস্টেম পারমিশন" to
                    "অ্যাপ্লিকেশনটি শুধুমাত্র সেইসব কাজের জন্য সিস্টেম অনুমতি চায় যা সরাসরি ফিচারটির সাথে জড়িত। যেমন—পিডিএফ এক্সপোর্ট বা ব্যাকআপ ফাইলটি আপনার মেমোরিতে সেভ করার জন্য শুধুমাত্র স্ট্যান্ডার্ড স্টোরেজ পারমিশন ব্যবহৃত হয়। ক্যামেরা, অডিও রেকর্ডিং, কন্টাক্ট বা জিপিএস ট্র্যাকিংয়ের মতো সংবেদনশীল পারমিশন অ্যাপে সম্পূর্ণ নিষিদ্ধ।",

            "৭. ব্যাকআপ ফাইল ও ব্যবহারকারীর সম্পূর্ণ কর্তৃত্ব" to
                    "যখন আপনি ব্যাকআপ এক্সপোর্ট করেন, তখন সেটি আপনার ডিভাইসের স্টোরেজে একটি প্লেইন/এনকোডেড JSON ফাইল হিসেবে জমা হয়। এই ফাইলটি আপনি চাইলে নিজের গুগল ড্রাইভে, পেনড্রাইভে বা ইমেইলে ম্যানুয়ালি কপি করে রাখতে পারেন। এই ফাইলের সুরক্ষা ও সংরক্ষণের সম্পূর্ণ কর্তৃত্ব আপনার নিজের।",

            "৮. শিশুদের গোপনীয়তা ও সার্বজনীন নিরাপত্তা" to
                    "অ্যাপটিতে কোনো অবাঞ্ছিত কন্টেন্ট, বিজ্ঞাপন বা অনলাইন যোগাযোগের সুবিধা না থাকায় এটি শিশু, শিক্ষার্থী, বয়োজ্যেষ্ঠ এবং যেকোনো বয়সের মানুষের জন্য সম্পূর্ণ নিরাপদ ও ক্ষতিকর প্রভাবমুক্ত।",

            "৯. নীতিমালার হালনাগাদ" to
                    "ভবিষ্যতে অ্যাপ্লিকেশনে নতুন কোনো স্থানীয় সুবিধা বা আপডেট যোগ করা হলে এই নীতিমালা প্রাসঙ্গিকভাবে হালনাগাদ হতে পারে। তবে আমাদের শতভাগ অফলাইন ও জিরো-ট্র্যাকিং অঙ্গীকার সর্বদা অপরিবর্তনীয় থাকবে।"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = PrimaryBurgundy)
                        Text(
                            text = "গোপনীয়তা ও ডেটা সুরক্ষার ঘোষণাপত্র",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBurgundy,
                                fontSize = 17.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "কার্যকর তারিখ: ১ জানুয়ারি, ২০২৬ • আপনার ব্যক্তিগত তথ্যের পূর্ণ নিরাপত্তা ও স্বাধীনতা নিশ্চিত করতে আমাদের সর্বোচ্চ স্বচ্ছতা।",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }

        itemsIndexed(privacySections) { _, (title, body) ->
            InfoSectionCard(title = title, icon = Icons.Default.CheckCircle) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextDark,
                        lineHeight = 22.sp,
                        fontSize = 13.5.sp
                    )
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 4. ব্যবহারের শর্তাবলী (Terms of Service Tab)
// -------------------------------------------------------------
@Composable
fun TermsOfServiceTab() {
    val termsSections = remember {
        listOf(
            "১. শর্তাবলীর গ্রহণযোগ্যতা" to
                    "Notora অ্যাপটি ইনস্টল বা ব্যবহারের মাধ্যমে আপনি এই ব্যবহারের শর্তাবলীর সাথে সম্পূর্ণ সম্মত বলে গণ্য হবেন। আপনি যদি এই শর্তাবলীর কোনো অংশে একমত না হন, তবে অ্যাপটি ব্যবহার থেকে বিরত থাকার অনুরোধ করা হলো।",

            "২. মেধা সম্পত্তি ও নোটের নিরঙ্কুশ মালিকানা (Intellectual Property)" to
                    "আপনার রচিত নোট, তালিকা, ধারণা, পরিকল্পনা বা যেকোনো টেক্সট কন্টেন্টের একচ্ছত্র মেধা সম্পত্তি ও কপিরাইটের একমাত্র মালিক আপনি নিজে। Notora বা এর ডেভেলপাররা আপনার কোনো লেখার উপর মালিকানা বা স্বত্ব দাবি করে না।",

            "৩. সফটওয়্যার লাইসেন্স ও ব্যক্তিগত ব্যবহারের অধিকার" to
                    "আপনাকে অ্যাপ্লিকেশনটি ব্যক্তিগত, পেশাগত ও দৈনন্দিন নোট লেখার উদ্দেশ্যে ব্যবহারের জন্য একটি অপরিবর্তনীয়, অ-হস্তান্তরযোগ্য ও বিনামূল্যে ব্যক্তিগত লাইসেন্স প্রদান করা হলো। আপনি অ্যাপটির সোর্স কোড রিভার্স-ইঞ্জিনিয়ারিং, ডিসঅ্যাসেম্বল বা অননুমোদিত অনুলিপি তৈরি করতে পারবেন না।",

            "৪. স্থানীয় ডেটা সংরক্ষণ ও ব্যাকআপের দায়িত্ব" to
                    "যেহেতু অ্যাপ্লিকেশনটি ক্লাউডহীন এবং সম্পূর্ণ অফলাইনে কাজ করে, তাই ডিভাইস হারিয়ে যাওয়া, ফোন রিসেট বা ভুলবশত ডেটা মুছে ফেলার ঝুঁকি এড়াতে নিয়মিত 'ব্যাকআপ' নেওয়া ব্যবহারকারীর একান্ত দায়িত্ব। ডেভেলপার টিম স্থানীয়ভাবে হারিয়ে যাওয়া ডেটার জন্য দায়ী থাকবে না।",

            "৫. পিডিএফ ও এক্সপোর্ট করা নথির ব্যবহার" to
                    "অ্যাপ্লিকেশন থেকে তৈরি করা পিডিএফ ডকুমেন্ট আপনি নিজের নোট বা নথিপত্র প্রকাশ, মুদ্রণ, শেয়ার বা ব্যক্তিগত সংকলনের জন্য স্বাধীনভাবে ব্যবহার করতে পারেন। তবে অন্যের কপিরাইটযুক্ত কন্টেন্ট বেআইনিভাবে নকল বা বিতরণ করা কঠোরভাবে পরিহারযোগ্য।",

            "৬. ওয়ারেন্টি দায়মুক্তি (Disclaimer of Warranties)" to
                    "অ্যাপ্লিকেশনটি 'যেমন আছে' (AS IS) এবং 'যথাউপলব্ধ' (AS AVAILABLE) ভিত্তিতে সরবরাহ করা হয়েছে। অ্যাপটি ত্রুটিহীনভাবে কাজ করার সর্বোচ্চ প্রচেষ্টা থাকা সত্ত্বেও কোনো অপ্রত্যাশিত অপারেটিং সিস্টেম ক্র্যাশ বা ডেটা ক্ষতির জন্য কোনো প্রকার আর্থিক দায় বর্তাবে না।",

            "৭. শর্তাবলী সংশোধন ও পরিবর্তন" to
                    "অ্যাপের মানোন্নয়ন ও আইনি বিধিবিধানের সাথে সামঞ্জস্য রেখে কর্তৃপক্ষ যেকোনো সময় এই শর্তাবলী পরিমার্জন বা হালনাগাদ করার অধিকার সংরক্ষণ করে। হালনাগাদকৃত শর্তাবলী এই স্ক্রিনে প্রদর্শনের সাথে সাথেই কার্যকর হবে।"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBurgundy)
                        Text(
                            text = "ব্যবহারের আইনি নীতিমালা ও শর্তাবলী",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBurgundy,
                                fontSize = 17.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "সর্বশেষ হালনাগাদ: জানুয়ারি ২০২৬ • সুষ্ঠু ও নিরাপদ নোট ব্যবহারের জন্য প্রণীত শর্তসমূহ।",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }

        itemsIndexed(termsSections) { _, (title, body) ->
            InfoSectionCard(title = title, icon = Icons.Default.CheckCircle) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextDark,
                        lineHeight = 22.sp,
                        fontSize = 13.5.sp
                    )
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Common Reusable Glassmorphism Card
// -------------------------------------------------------------
@Composable
fun InfoSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AccentGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBurgundy,
                        fontSize = 15.5.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = AccentGold.copy(alpha = 0.25f), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}
