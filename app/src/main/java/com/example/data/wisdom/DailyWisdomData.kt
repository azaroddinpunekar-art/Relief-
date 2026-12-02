package com.example.data.wisdom

import java.time.LocalDate

data class DailyWisdomSpec(
    val quranId: String,
    val gitaId: String,
    val reflectionEn: String,
    val reflectionHi: String,
    val lessonEn: String,
    val lessonHi: String
)

object DailyWisdomCatalog {
    // Non-repeating daily rotation across verified, deeply meaningful Quran & Gita verses
    private val entries = listOf(
        DailyWisdomSpec(
            quranId = "Q:94:5",
            gitaId = "G:2:14",
            reflectionEn = "Difficulties are real, yet neither scripture treats hardship as permanent. Resilience grows when we remember that seasons pass and relief is woven into perseverance.",
            reflectionHi = "कठिनाइयाँ वास्तविक हैं, लेकिन कोई भी ग्रंथ उन्हें स्थायी नहीं मानता। धैर्य और प्रयास के साथ कठिनाइयों के बीच ही राहत का मार्ग निकलता है।",
            lessonEn = "Today, face one difficult task calmly without catastrophizing the outcome.",
            lessonHi = "आज किसी एक कठिन कार्य का सामना बिना घबराए शांत मन से करें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:2:286",
            gitaId = "G:2:47",
            reflectionEn = "You are never asked to carry what is beyond your real capacity, nor can you control every outcome. Focus on sincere effort today.",
            reflectionHi = "आपसे कभी आपकी क्षमता से अधिक बोझ उठाने की अपेक्षा नहीं की जाती। आज केवल अपने ईमानदार प्रयास पर ध्यान केंद्रित करें।",
            lessonEn = "Give your full attention to the process of one duty today, then release anxiety over the result.",
            lessonHi = "आज अपने एक कर्तव्य को पूरी निष्ठा से निभाएं और परिणाम की चिंता छोड़ दें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:3:134",
            gitaId = "G:2:56",
            reflectionEn = "Inner strength is visible not when everything goes smoothly, but when provocation meets poise and self-restraint.",
            reflectionHi = "सच्ची शक्ति तब नहीं दिखती जब सब कुछ आसान हो, बल्कि तब दिखती है जब उकसावे के बावजूद आप शांत और संयमित रहते हैं।",
            lessonEn = "Pause for five slow breaths before responding to any frustrating message or comment today.",
            lessonHi = "आज किसी भी चिढ़ाने वाली बात पर प्रतिक्रिया देने से पहले पाँच गहरी सांसें लें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:16:90",
            gitaId = "G:12:13",
            reflectionEn = "Fairness and friendliness toward all beings form the foundation of spiritual character.",
            reflectionHi = "न्याय, करुणा और सभी के प्रति मैत्री भाव आध्यात्मिक चरित्र की सच्ची नींव हैं।",
            lessonEn = "Offer genuine appreciation or help to someone who cannot repay you today.",
            lessonHi = "आज किसी ऐसे व्यक्ति की मदद या सराहना करें जिससे आपको किसी लाभ की अपेक्षा न हो।"
        ),
        DailyWisdomSpec(
            quranId = "Q:13:28",
            gitaId = "G:2:64",
            reflectionEn = "Restlessness fades when the mind is anchored in remembrance, gratitude, and self-mastery.",
            reflectionHi = "जब मन कृतज्ञता, ध्यान और संयम में स्थिर होता है, तब भीतर की अशांति स्वयं शांत होने लगती है।",
            lessonEn = "Spend ten quiet minutes away from screens reflecting on three blessings in your life.",
            lessonHi = "आज स्क्रीन से दूर दस शांत मिनट बिताकर अपने जीवन की तीन अच्छी बातों के लिए आभार मानें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:17:23",
            gitaId = "G:17:15",
            reflectionEn = "How we speak to parents, elders, and loved ones reveals the depth of our ethics.",
            reflectionHi = "हम अपने माता-पिता, बड़ों और प्रियजनों से कैसे बात करते हैं, यही हमारे संस्कारों की पहचान है।",
            lessonEn = "Call or sit with an elder or parent today and listen attentively without rushing.",
            lessonHi = "आज अपने माता-पिता या किसी वरिष्ठ परिजन से शांति से बात करें और उनकी बात ध्यान से सुनें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:31:18",
            gitaId = "G:13:7",
            reflectionEn = "True dignity requires no arrogance. Humility keeps our hearts open to learning and empathy.",
            reflectionHi = "सच्ची गरिमा को अहंकार की आवश्यकता नहीं होती। विनम्रता हमारे हृदय को सीखने और करुणा के लिए खुला रखती है।",
            lessonEn = "Acknowledge someone else's contribution generously today without seeking spotlight.",
            lessonHi = "आज बिना किसी श्रेय की इच्छा के किसी दूसरे के अच्छे काम की खुलकर सराहना करें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:4:135",
            gitaId = "G:16:2",
            reflectionEn = "Integrity means choosing fairness and truthfulness even when convenience tempts us to cut corners.",
            reflectionHi = "सत्यनिष्ठा का अर्थ है सुविधा या स्वार्थ के बावजूद न्याय और ईमानदारी के मार्ग पर बने रहना।",
            lessonEn = "Be completely transparent in one small promise or commitment today.",
            lessonHi = "आज अपने किसी एक छोटे वादे या जिम्मेदारी को पूरी पारदर्शिता के साथ निभाएं।"
        ),
        DailyWisdomSpec(
            quranId = "Q:41:34",
            gitaId = "G:16:3",
            reflectionEn = "Answering harshness with grace breaks cycles of hostility and protects your own peace.",
            reflectionHi = "कठोरता का उत्तर विनम्रता और क्षमा से देना शत्रुता के चक्र को तोड़ता है और मन को शांत रखता है।",
            lessonEn = "Choose a calm, respectful tone if someone speaks impatiently to you today.",
            lessonHi = "यदि आज कोई आपसे अधीरता से बात करे, तो भी शांत और सम्मानजनक स्वर में उत्तर दें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:2:261",
            gitaId = "G:17:20",
            reflectionEn = "Generosity multiplies goodness in society when offered with sincerity and humility.",
            reflectionHi = "जब दान और सहायता निःस्वार्थ भाव से किए जाते हैं, तो वे समाज में भलाई को कई गुना बढ़ा देते हैं।",
            lessonEn = "Share food, knowledge, or quiet support with someone in need today.",
            lessonHi = "आज किसी जरूरतमंद के साथ भोजन, ज्ञान या विनम्र सहायता साझा करें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:20:114",
            gitaId = "G:4:38",
            reflectionEn = "Wisdom purifies confusion and guides daily action with clarity.",
            reflectionHi = "सच्चा ज्ञान मन की उलझन को दूर करता है और हमारे दैनिक कर्मों को स्पष्ट दिशा देता है।",
            lessonEn = "Read one thoughtful chapter or verse slowly today instead of skimming headlines.",
            lessonHi = "आज तेज़ी से समाचार स्क्रॉल करने के बजाय एक सार्थक अध्याय या श्लोक/आयत ध्यान से पढ़ें।"
        ),
        DailyWisdomSpec(
            quranId = "Q:99:7",
            gitaId = "G:6:5",
            reflectionEn = "No small act of kindness is ever wasted. Each mindful choice shapes who we become.",
            reflectionHi = "भलाई का कोई भी छोटा कार्य व्यर्थ नहीं जाता। हमारा हर सचेत निर्णय हमारे व्यक्तित्व को गढ़ता है।",
            lessonEn = "Do one quiet good deed today that nobody else knows about.",
            lessonHi = "आज कोई एक छोटा अच्छा काम चुपचाप करें जिसके बारे में किसी को न बताएं।"
        )
    )

    fun specForDate(date: LocalDate = LocalDate.now()): DailyWisdomSpec {
        val dayIndex = (date.year * 366 + date.dayOfYear) % entries.size
        return entries[dayIndex]
    }
}
