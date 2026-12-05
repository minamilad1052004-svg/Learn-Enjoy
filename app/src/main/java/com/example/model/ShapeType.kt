package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralRed
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.PlayfulBlue
import com.example.ui.theme.RosePink
import com.example.ui.theme.SunnyGold

enum class ShapeType(
    val arabicName: String,
    val simpleDefinition: String,
    val funExamples: String,
    val defaultColor: Color,
) {
    CIRCLE(
        arabicName = "الدائرة",
        simpleDefinition = "شكل مستدير جميل ليس له أضلاع ولا زوايا، يتدحرج بسهولة!",
        funExamples = "مثل: الشمس، الكرة، والعجلة",
        defaultColor = CoralRed,
    ),
    SQUARE(
        arabicName = "المربع",
        simpleDefinition = "شكل له أربعة أضلاع متساوية تماماً وأربع زوايا جميلة.",
        funExamples = "مثل: المكعب، النافذة، وعلبة الهدايا",
        defaultColor = PlayfulBlue,
    ),
    TRIANGLE(
        arabicName = "المثلث",
        simpleDefinition = "شكل له ثلاثة أضلاع مستقيمة وثلاث زوايا حادة.",
        funExamples = "مثل: قطعة البيتزا، الهرم، وشراع القارب",
        defaultColor = LeafGreen,
    ),
    RECTANGLE(
        arabicName = "المستطيل",
        simpleDefinition = "شكل له أربعة أضلاع؛ ضلعان طويلان متقابلان وضلعان قصيران.",
        funExamples = "مثل: الباب، الكتاب، والسبورة",
        defaultColor = BerryPurple,
    ),
    STAR(
        arabicName = "النجمة",
        simpleDefinition = "شكل لامع جميل له خمسة رؤوس متلألئة تضيء السماء.",
        funExamples = "مثل: نجوم السماء ونجم البحر",
        defaultColor = SunnyGold,
    ),
    HEART(
        arabicName = "القلب",
        simpleDefinition = "شكل لطيف يعبر عن المحبة واللطف، منحني من الأعلى ومدبب من الأسفل.",
        funExamples = "مثل: بطاقة المحبة وبالون القلب",
        defaultColor = RosePink,
    ),
}
