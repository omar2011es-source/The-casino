package com.example

enum class Category(val displayName: String) {
    COUNTRIES("أعلام"),
    MATH("حساب صعبة"),
    RELIGION("دينية"),
    MEDIA("أفلام وأغاني"),
    SPORTS("رياضية"),
    GENERAL("معلومات عامة"),
    REVERSED_WORDS("كلمات معكوسة")
}

data class Question(
    val text: String,
    val answer: String,
    val category: Category
)

object QuestionsData {

    val countriesQuestions = listOf(
        Question("بلد المليون ونصف المليون شهيد؟", "الجزائر", Category.COUNTRIES),
        Question("بلاد الرافدين؟", "العراق", Category.COUNTRIES),
        Question("هبة النيل؟", "مصر", Category.COUNTRIES),
        Question("بلاد الحرمين؟", "السعودية", Category.COUNTRIES),
        Question("تعرف بمدينة الضباب؟", "لندن", Category.COUNTRIES),
        Question("بلد المليون نخلة؟", "البحرين", Category.COUNTRIES),
        Question("عاصمة النور؟", "باريس", Category.COUNTRIES),
        Question("بلد الأرز؟", "لبنان", Category.COUNTRIES),
        Question("مدينة التلال السبع؟", "روما", Category.COUNTRIES),
        Question("تلقب ببلاد الفرنجة قديمًا؟", "فرنسا", Category.COUNTRIES),
        Question("تلقب ببلاد ما وراء النهر؟", "أوزبكستان", Category.COUNTRIES),
        Question("المملكة المتوكلية قديماً؟", "اليمن", Category.COUNTRIES),
        Question("بلد الشمس المشرقة؟", "اليابان", Category.COUNTRIES),
        Question("أين يقع مقر الأمم المتحدة؟", "نيويورك (الولايات المتحدة)", Category.COUNTRIES),
        Question("أصغر دولة في العالم مساحة؟", "الفاتيكان", Category.COUNTRIES),
        Question("دولة تقع في قارتين (أوروبا وآسيا)؟", "تركيا / روسيا", Category.COUNTRIES),
        Question("أكبر دولة في العالم من حيث المساحة؟", "روسيا", Category.COUNTRIES),
        Question("دولة يمر بها خط الاستواء وخط غرينتش معاً؟", "لا يوجد (يتقاطعان في المحيط)", Category.COUNTRIES),
        Question("ما هي عاصمة أستراليا؟", "كانبرا", Category.COUNTRIES),
        Question("ما هي عاصمة كندا؟", "أوتاوا", Category.COUNTRIES)
    )

    val religiousQuestions = listOf(
        Question("من هو أول الخلفاء الراشدين؟", "أبو بكر الصديق", Category.RELIGION),
        Question("ما هي السورة التي تسمى قلب القرآن؟", "سورة يس", Category.RELIGION),
        Question("كم عدد سور القرآن الكريم؟", "114 سورة", Category.RELIGION),
        Question("من هو النبي الذي ابتلعه الحوت؟", "يونس عليه السلام", Category.RELIGION),
        Question("ما هي أطول سورة في القرآن الكريم؟", "سورة البقرة", Category.RELIGION),
        Question("من هو خاتم الأنبياء والمرسلين؟", "محمد صلى الله عليه وسلم", Category.RELIGION),
        Question("في أي غار كان يتعبد النبي قبل البعثة؟", "غار حراء", Category.RELIGION),
        Question("ما هو أول ما يحاسب عليه العبد يوم القيامة؟", "الصلاة", Category.RELIGION),
        Question("من هي ذات النطاقين؟", "أسماء بنت أبي بكر", Category.RELIGION),
        Question("ما هي السورة التي لا تبدأ بالبسملة؟", "سورة التوبة", Category.RELIGION),
        Question("من هو الصحابي الجليل الذي لقب بـ 'أسد الله'؟", "حمزة بن عبد المطلب", Category.RELIGION),
        Question("ما هي القبلة الأولى للمسلمين؟", "المسجد الأقصى", Category.RELIGION),
        Question("من الذي جمع القرآن الكريم في مصحف واحد؟", "أبو بكر الصديق", Category.RELIGION),
        Question("ما هي السورة التي تعدل ثلث القرآن؟", "سورة الإخلاص", Category.RELIGION),
        Question("من هو النبي الملقب بكليم الله؟", "موسى عليه السلام", Category.RELIGION),
        Question("ما هي الغزوة التي جرح فيها النبي وكُسرت رباعيته؟", "غزوة أحد", Category.RELIGION),
        Question("من هو أول مؤذن في الإسلام؟", "بلال بن رباح", Category.RELIGION),
        Question("كم عدد أركان الإسلام؟", "خمسة أركان", Category.RELIGION),
        Question("سورة في القرآن تسمى عروس القرآن؟", "سورة الرحمن", Category.RELIGION),
        Question("من هي أول زوجات النبي محمد صلى الله عليه وسلم؟", "خديجة بنت خويلد", Category.RELIGION)
    )

    val mediaQuestions = listOf(
        Question("من قام بدور 'الجوكر' في The Dark Knight؟", "هيث ليدجر", Category.MEDIA),
        Question("فيلم محمد هنيدي بدور طالب في الجامعة الأمريكية؟", "صعيدي في الجامعة الأمريكية", Category.MEDIA),
        Question("فيلم حصد 11 جائزة أوسكار عن غرق سفينة؟", "تيتانيك", Category.MEDIA),
        Question("من هو بطل سلسلة Mission Impossible؟", "توم كروز", Category.MEDIA),
        Question("مسرحية بطولة عادل إمام وسعيد صالح ويونس شلبي؟", "مدرسة المشاغبين", Category.MEDIA),
        Question("من صاحب أغنية 'تملي معاك'؟", "عمرو دياب", Category.MEDIA),
        Question("فيلم أنيميشن عن أسد يُدعى سيمبا؟", "الأسد الملك", Category.MEDIA),
        Question("من هي 'كوكب الشرق'؟", "أم كلثوم", Category.MEDIA),
        Question("مسلسل فانتازيا عن صراع عائلات على العرش الحديدي؟", "صراع العروش", Category.MEDIA),
        Question("من هو الفنان الملقب بـ 'العندليب الأسمر'؟", "عبد الحليم حافظ", Category.MEDIA),
        Question("من أخرج فيلم 'Interstellar'؟", "كريستوفر نولان", Category.MEDIA),
        Question("من أدى دور 'جاك سبارو'؟", "جوني ديب", Category.MEDIA),
        Question("من هو موسيقار الأجيال؟", "محمد عبد الوهاب", Category.MEDIA),
        Question("سلسلة أفلام عن السحر ومدرسة هوجوورتس؟", "هاري بوتر", Category.MEDIA),
        Question("ما هو أول فيلم كرتون ناطق طويل لديزني؟", "سنو وايت والأقزام السبعة", Category.MEDIA),
        Question("من هي بطلة مسلسل 'لعبة الحبار' (Squid Game) الكوري؟", "هويون جونغ", Category.MEDIA),
        Question("من غنى أغنية 'أما براوة'؟", "نجاة الصغيرة", Category.MEDIA),
        Question("فيلم عن عالم أحلام متداخلة بطولة ليوناردو دي كابريو؟", "Inception", Category.MEDIA),
        Question("من هو مخرج فيلم 'الممر' المصري؟", "شريف عرفة", Category.MEDIA),
        Question("ما اسم السلسلة التي يظهر فيها شخصية 'توني ستارك'؟", "آيرون مان / مارفل", Category.MEDIA)
    )

    val sportsQuestions = listOf(
        Question("من هو اللاعب الأكثر تتويجاً بالكرة الذهبية؟", "ليونيل ميسي", Category.SPORTS),
        Question("أي دولة فازت بكأس العالم 2018؟", "فرنسا", Category.SPORTS),
        Question("من هو الهداف التاريخي لدوري أبطال أوروبا؟", "كريستيانو رونالدو", Category.SPORTS),
        Question("أي نادي يلقب بـ 'القلعة البيضاء' في مصر؟", "الزمالك", Category.SPORTS),
        Question("في أي عام أقيمت أول بطولة لكأس العالم؟", "1930", Category.SPORTS),
        Question("من هو النادي الأكثر تتويجاً بدوري أبطال أوروبا؟", "ريال مدريد", Category.SPORTS),
        Question("ما هو المنتخب الذي فاز بكأس العالم 5 مرات؟", "البرازيل", Category.SPORTS),
        Question("من هو اللاعب المصري الذي فاز بدوري أبطال أوروبا؟", "محمد صلاح", Category.SPORTS),
        Question("أين أقيمت كأس العالم 2022؟", "قطر", Category.SPORTS),
        Question("النادي الملقب بـ 'الشياطين الحمر' في إنجلترا؟", "مانشستر يونايتد", Category.SPORTS),
        Question("أي دولة فازت بكأس العالم 2022؟", "الأرجنتين", Category.SPORTS),
        Question("من هو النادي الإسباني الملقب بـ 'البلوغرانا'؟", "برشلونة", Category.SPORTS),
        Question("من سجل هدف 'يد الله' الشهير؟", "دييغو مارادونا", Category.SPORTS),
        Question("أين يقع مقر الفيفا؟", "سويسرا", Category.SPORTS),
        Question("من فاز بدوري أبطال إفريقيا 2020؟", "الأهلي المصري", Category.SPORTS),
        Question("من هو اللاعب الملقب بالظاهرة؟", "رونالدو البرازيلي", Category.SPORTS),
        Question("أين أقيمت أول ألعاب أولمبية حديثة 1896؟", "أثينا (اليونان)", Category.SPORTS),
        Question("من هو أسطورة الملاكمة الملقب بالأعظم؟", "محمد علي كلاي", Category.SPORTS),
        Question("ما هو طول ملعب كرة القدم القانوني دولياً؟", "100 إلى 110 متر", Category.SPORTS),
        Question("كم عدد لاعبي فريق كرة السلة؟", "5 لاعبين", Category.SPORTS)
    )

    val generalQuestions = listOf(
        Question("ما هو أطول نهر في العالم؟", "نهر النيل", Category.GENERAL),
        Question("ما هو الغاز الذي نتنفسه وضروري للحياة؟", "الأكسجين", Category.GENERAL),
        Question("كم عدد قارات العالم؟", "7 قارات", Category.GENERAL),
        Question("ما هو الكوكب الأقرب للشمس؟", "عطارد", Category.GENERAL),
        Question("من هو مخترع المصباح الكهربائي؟", "توماس إديسون", Category.GENERAL),
        Question("ما هو أسرع حيوان بري في العالم؟", "الفهد", Category.GENERAL),
        Question("ما هي عاصمة اليابان؟", "طوكيو", Category.GENERAL),
        Question("ما هو المعدن السائل في درجة الحرارة العادية؟", "الزئبق", Category.GENERAL),
        Question("ما هو أكبر محيط في العالم؟", "المحيط الهادئ", Category.GENERAL),
        Question("كم عدد أسنان الإنسان البالغ الكاملة؟", "32 سناً", Category.GENERAL),
        Question("أين يقع تمثال الحرية؟", "نيويورك", Category.GENERAL),
        Question("الحيوان الملقب بـ 'سفينة الصحراء'؟", "الجمل", Category.GENERAL),
        Question("ما اللون الناتج عن خلط الأحمر والأصفر؟", "البرتقالي", Category.GENERAL),
        Question("من رسم لوحة 'الموناليزا'؟", "ليوناردو دا فينشي", Category.GENERAL),
        Question("ما هي عاصمة السعودية؟", "الرياض", Category.GENERAL),
        Question("ما هو العنصر الأكثر وفرة في الكون؟", "الهيدروجين", Category.GENERAL),
        Question("ما هو أطول حيوان في العالم؟", "الزرافة", Category.GENERAL),
        Question("من هو مؤسس شركة مايكروسوفت؟", "بيل غيتس", Category.GENERAL),
        Question("من اكتشف الجاذبية الأرضية؟", "إسحاق نيوتن", Category.GENERAL),
        Question("أكبر صحراء في العالم؟", "الصحراء الكبرى", Category.GENERAL)
    )

    val wordsList = listOf(
        "تكنولوجيا", "كمبيوتر", "خوارزمية", "برمجة", "تطبيق", "مستقبل",
        "ذكاء اصطناعي", "شبكة العنكبوتية", "معلومات", "إنترنت",
        "استكشاف", "مغامرة", "طبيعة", "جغرافيا", "تاريخ", "حضارة",
        "موسيقى", "فلسفة", "هندسة", "رياضيات", "فيزياء", "كيمياء",
        "مجرة", "فضاء", "كواكب", "نجوم", "شمس", "قمر",
        "ديمقراطية", "حرية", "سلام", "عدالة", "قانون", "اقتصاد"
    )

    fun generateReversedWordQuestion(): Question {
        val word = wordsList.random()
        val reversed = word.reversed()
        return Question(reversed, word, Category.REVERSED_WORDS)
    }

    fun generateMathQuestion(): Question {
        val operations = listOf("+", "-", "*", "/", "complex_mix")
        val op = operations.random()
        val qText: String
        val ans: String
        when (op) {
            "+" -> {
                val a = (1000..9999).random()
                val b = (1000..9999).random()
                qText = "$a + $b = ؟"
                ans = (a + b).toString()
            }
            "-" -> {
                val a = (5000..9999).random()
                val b = (1000..a).random()
                qText = "$a - $b = ؟"
                ans = (a - b).toString()
            }
            "*" -> {
                val a = (15..99).random()
                val b = (15..99).random()
                qText = "$a × $b = ؟"
                ans = (a * b).toString()
            }
            "/" -> {
                val b = (15..99).random()
                val ansInt = (15..99).random()
                val a = b * ansInt
                qText = "$a ÷ $b = ؟"
                ans = ansInt.toString()
            }
            "complex_mix" -> {
                val a = (10..50).random()
                val b = (2..9).random()
                val c = (10..100).random()
                qText = "($a × $b) + $c = ؟"
                ans = ((a * b) + c).toString()
            }
            else -> { qText = ""; ans = "" }
        }
        return Question(qText, ans, Category.MATH)
    }

    fun getRandomQuestion(category: Category): Question {
        return when (category) {
            Category.COUNTRIES -> countriesQuestions.random()
            Category.RELIGION -> religiousQuestions.random()
            Category.MEDIA -> mediaQuestions.random()
            Category.SPORTS -> sportsQuestions.random()
            Category.GENERAL -> generalQuestions.random()
            Category.MATH -> generateMathQuestion()
            Category.REVERSED_WORDS -> generateReversedWordQuestion()
        }
    }
}
