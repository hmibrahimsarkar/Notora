package com.example.utils

import android.content.Context
import android.graphics.Typeface
import java.io.File

data class FontInfo(
    val id: String,
    val name: String,
    val description: String,
    val sampleText: String = "আমাদের সুন্দর পৃথিবী প্রতিদিন নতুন সম্ভাবনার দ্বার খুলে দেয়।",
    val tag: String = "নোট লিপি",
    val fallbackTypeface: Typeface
)

object FontManager {

    val fonts: List<FontInfo> = listOf(
        FontInfo("default", "ডিফল্ট (System)", "সাধারণ সিস্টেম লিপি", "সহজ ও সাবলীল নোট লেখার আদর্শ মাধ্যম...", "পঠন লিপি", Typeface.DEFAULT),
        FontInfo("basanti", "বাসন্তী ইউনিকোড", "কোমল ও অলংকৃত চমৎকার লিপি", "জ্ঞানের আলো ছড়িয়ে পড়ুক দিগন্ত জুড়ে...", "বসন্ত লিপি", Typeface.create(Typeface.SERIF, Typeface.NORMAL)),
        FontInfo("mohinee", "মোহিনী ইউনিকোড", "সুশ্রী নান্দনিক বাংলা লিপি", "প্রতিটি শুভ কাজের শুরুতে একাগ্রতা প্রয়োজন...", "নান্দনিক", Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)),
        FontInfo("atma", "আত্মা মিডিয়াম", "গভীর ও ভাবগম্ভীর স্পষ্ট লিপি", "শান্ত মনে নেওয়া সিদ্ধান্ত সর্বদা দীর্ঘস্থায়ী হয়...", "ভাবগম্ভীর", Typeface.create(Typeface.SERIF, Typeface.ITALIC)),
        FontInfo("kalpana", "কল্পনা ইউনিকোড", "কল্পনাশ্রয়ী সূক্ষ্ম অক্ষরমালা", "দূর দিগন্তের পানে তাকিয়ে ভাবি অনাগত ভবিষ্যতের কথা...", "কল্পনালিপি", Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)),
        FontInfo("ruposi", "রূপসী বাংলা বোল্ড", "উজ্জ্বল ও ভারী শিরোনাম লিপি", "বাংলার শ্যামল প্রান্তর আর রূপালি নদীর মায়াবী রূপ...", "চিরায়ত", Typeface.create(Typeface.DEFAULT, Typeface.BOLD)),
        FontInfo("alinur", "আলিনুর চিত্রাবলী", "চিত্রাত্মক বাঁকা শৈল্পিক লিপি", "ঝিরিঝিরি বৃষ্টিতে স্নিগ্ধ বাতাস ছড়িয়ে দেয় সতেজতা...", "শৈল্পিক লিপি", Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)),
        FontInfo("mahfuz", "মাহফুজ ফন্ট", "মার্জিত ও পরিষ্কার নোট লিপি", "কঠোর পরিশ্রম আর অধ্যবসায় সাফল্যের মূল চাবিকাঠি...", "মার্জিত লিপি", Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)),
        FontInfo("solaiman", "সোলাইমানলিপি", "জনপ্রিয় পরিষ্কার অনলাইন লিপি", "দৈনন্দিন কাজের তালিকা ও জরুরি হিসাব সাজিয়ে রাখুন...", "অনলাইন লিপি", Typeface.create("sans-serif-medium", Typeface.NORMAL)),
        FontInfo("bengali_serif", "বাংলা শরিফ", "বই ও মুদ্রিত নথির স্টাইল", "বই পড়ার আনন্দ জীবনের অমূল্য সঞ্চয় হয়ে থাকে...", "মুদ্রিত লিপি", Typeface.create("serif", Typeface.BOLD)),
        FontInfo("bengali_sans", "বাংলা সান্স", "আধুনিক ডিজিটাল পঠন শৃঙ্খল", "প্রযুক্তির বিকাশ মানুষের জীবনকে করেছে গতিময়...", "ডিজিটাল", Typeface.create("sans-serif-light", Typeface.NORMAL)),
        FontInfo("bengali_cursive", "আলপনা প্রবাহ", "হাতে লেখা আলপনাময় লিপি", "স্মৃতিময় দিনের মুহূর্তগুলো লিখে রাখা আনন্দের...", "আলপনাময়", Typeface.create("cursive", Typeface.NORMAL)),
        FontInfo("bengali_bold", "নোট বোল্ড", "দৃঢ় শিরোনামের জন্য সেরা", "মাইলফলক অর্জনের প্রতিটি ধাপ সুনির্দিষ্ট হওয়া চাই...", "বোল্ড লিপি", Typeface.create("sans-serif-black", Typeface.NORMAL)),
        FontInfo("bengali_light", "সূক্ষ্ম বর্ণ", "হালকা মার্জিত স্পষ্ট লিপি", "ভোরের শীতল বাতাস নতুন উদ্যমে দিন শুরু করতে শেখায়...", "সূক্ষ্ম বর্ণ", Typeface.create("sans-serif-thin", Typeface.NORMAL)),
        FontInfo("bengali_retro", "প্রাচীন লিপি", "ঐতিহাসিক পুথি ও পাণ্ডুলিপি", "পুরাতন ইতিহাস ও স্মৃতির পাতা খুলে দেখি কত কথা...", "পুথিশৈলী", Typeface.create("serif-monospace", Typeface.NORMAL)),
        FontInfo("bengali_calligraphy", "তুলির রেখা", "তুলির ছোঁয়ায় শৈল্পিক লিপি", "সৃজনশীল ভাবনা নতুন দিগন্তের সন্ধান দেয়...", "ক্যালোগ্রাফি", Typeface.create("cursive", Typeface.BOLD)),
        FontInfo("bengali_modern", "আধুনিক বাংলা", "সমকালীন মিনিমালিস্ট ডিজাইন", "নতুন দিনের আলোয় শুরু হোক নতুন পরিকল্পনা ও কর্মোদ্যম...", "আধুনিক", Typeface.create("sans-serif-condensed", Typeface.NORMAL)),
        FontInfo("bengali_poetic", "প্রবাহ লিপি", "সহজ ও প্রাঞ্জল প্রবাহ স্টাইল", "নদীর মতো অবিরাম বয়ে চলে জীবনের ধারা...", "প্রবাহ লিপি", Typeface.create("serif", Typeface.ITALIC)),
        FontInfo("bengali_classic", "চিরায়ত বাংলা", "ঐতিহ্যবাহী বাংলা বর্ণমালা", "চিত্ত যেথা ভয়শূন্য, উচ্চ যেথা শির...", "ঐতিহ্যবাহী", Typeface.create("serif-bold", Typeface.BOLD)),
        FontInfo("bengali_minimal", "সরল লিপি", "সহজ ও প্রাঞ্জল পঠনযোগ্যতা", "সহজ কথায় মনের কথা গুছিয়ে লেখার সুযোগ...", "সহজ লিপি", Typeface.create("sans-serif-smallcaps", Typeface.NORMAL)),
        FontInfo("bengali_handwriting", "হাতের লেখা", "ব্যক্তিগত ডায়েরির অনুভূতি", "আমার এই ডায়েরির পাতায় রইল কিছু মূল্যবান স্মৃতি...", "ডায়েরি লিপি", Typeface.create("casual", Typeface.NORMAL))
    )

    fun getTypeface(context: Context, fontId: String): Typeface {
        if (fontId == "default" || fontId.isBlank()) return Typeface.DEFAULT
        
        // Try assets fonts/fontId.ttf or fontId.otf
        val extensions = listOf(".ttf", ".otf")
        for (ext in extensions) {
            val assetPath = "fonts/$fontId$ext"
            try {
                return Typeface.createFromAsset(context.assets, assetPath)
            } catch (_: Exception) {
                // Ignore and try fallback
            }
        }

        // Return matched font's fallback style
        return fonts.find { it.id == fontId }?.fallbackTypeface ?: Typeface.DEFAULT
    }
}
