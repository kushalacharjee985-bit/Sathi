package com.example.data

import com.example.model.OfflineTemplate

object OfflinePhrasebook {

    val categories: List<Triple<String, String, String>> = listOf(
        Triple("apology", "দুঃখপ্রকাশ ও রাগ ভাঙানো", "Apology & De-escalation"),
        Triple("office", "অফিস ও বস সারভাইভাল", "Office & Late Arrival"),
        Triple("fcommerce", "এফ-কমার্স ও বিজনেস", "F-Commerce & Orders"),
        Triple("refusal", "ভদ্রভাবে না বলা", "Polite Refusal"),
        Triple("relatives", "আত্মীয়দের প্রশ্ন সামলানো", "Nosy Relatives"),
        Triple("love", "রোমান্টিক ও কেয়ারিং", "Love & Care"),
        Triple("eid", "ঈদ ও উৎসবের শুভেচ্ছা", "Eid & Festivals"),
        Triple("birthday", "জন্মদিন ও অভিনন্দন", "Birthday & Congrats"),
        Triple("friends", "বন্ধু আড্ডা ও মজা", "Friends & Banter"),
        Triple("networking", "পেশাদার ও ফলো-আপ", "Professional Follow-up")
    )

    private val rawByCategory: Map<String, List<Pair<String, String>>> = mapOf(
        "apology" to listOf(
            "BN" to "আমি সত্যিই আন্তরিকভাবে দুঃখিত। আমার এভাবে বলা একদমই ঠিক হয়নি।",
            "Banglish" to "Sotti bolte amar bhul hoyeche, eivabe kotha bola uchit hoyni. Sorry!",
            "BN" to "তোমার কষ্ট পাওয়াটা আমি বুঝতে পারছি। আমাকে একটু সময় দাও, সব ঠিক করে নিচ্ছি।",
            "Banglish" to "Tumi kosto peyecho eta ami bujhte parchi. Please rag kore theko na, kotha bolo.",
            "BN" to "রাগ করো না প্লিজ, তোমার সাথে কথা না বললে আমার একদমই ভালো লাগে না।",
            "Banglish" to "Arre bhai sorry na! Mon theke bolchi amar kono bad intention chilo na.",
            "BN" to "ভুলটা আমারই ছিল, কোনো অজুহাত দিচ্ছি না। মাফ করে দাও।",
            "Banglish" to "Ami janina keno emon korlam, kintu sotti ami khub guilty feel korchi.",
            "BN" to "চল সব ভুলে গিয়ে নতুন করে শুরু করি। চা খেতে খেতে কথা বলি?",
            "Banglish" to "Tomar mood ta thik hole call dio, ami wait korchi.",
            "BN" to "আমার ব্যস্ততার কারণে তোমাকে সময় দিতে পারিনি, এজন্য আমি খুবই লজ্জিত।",
            "Banglish" to "Ajke ektu pressure e chilam tai reply dite deri hoyeche, mind koro na please.",
            "BN" to "তুমি আমার কাছে অনেক গুরুত্বপূর্ণ, তোমার মন খারাপ দেখতে চাই না।",
            "Banglish" to "Amar bhul hoise, ekhon ki treat dile rag kombe bolo?",
            "BN" to "ভবিষ্যতে যেন এমন আর না হয়, সেদিকে আমি অবশ্যই খেয়াল রাখব।",
            "Banglish" to "Dosh amar e, tobe tumi chara amar ar ke ache bolo? Maf kore dao."
        ),
        "office" to listOf(
            "BN" to "স্যার, রাস্তায় প্রচণ্ড জ্যামের কারণে অফিসে পৌঁছাতে প্রায় ২০ মিনিট দেরি হতে পারে। দুঃখিত।",
            "Banglish" to "Sir, rastay heavy traffic er karone ajke 15-20 min late hote pare. Apologies!",
            "BN" to "আসসালামু আলাইকুম স্যার, আজ শরীরটা বেশ খারাপ লাগছে। আজকের দিনটি ছুটি পেলে কৃতজ্ঞ থাকব; জরুরি কাজগুলো বাসা থেকে সাপোর্ট দেব।",
            "Banglish" to "Vaiya, aaj amar ektu high fever ashche, ajke office jete parbo na. Urgent kaj gulo basha thekei dekhe dicchi.",
            "BN" to "রিপোর্টটির কাজ প্রায় শেষ পর্যায়ে, আজ বিকেল ৪টার মধ্যেই আপনার মেইলে পাঠিয়ে দিচ্ছি।",
            "Banglish" to "Update ta check korechi, ajke EOD er moddhei final file ta share kore dibo.",
            "BN" to "মিটিংয়ের লিংকটি শেয়ার করার জন্য ধন্যবাদ। আমি নির্দিষ্ট সময়েই জয়েন করছি।",
            "Banglish" to "Meeting e thakbo, tobe amar arekta call ses kore 5 mins pore join korchi.",
            "BN" to "এই প্রজেক্টের ডেডলাইনটি কি আরও একদিন বাড়ানো সম্ভব? তাহলে কোয়ালিটি আরও ভালো করতে পারব।",
            "Banglish" to "Sir, ei task tar quality ensure korar jonno jodi kal dupur porjonto time pawa jeto khub valo hoto.",
            "BN" to "আপনার ফিডব্যাকের জন্য ধন্যবাদ। প্রয়োজনীয় পরিবর্তনগুলো করে আবার পাঠাচ্ছি।",
            "Banglish" to "Got it, feedback onujayi edit kore update dicchi.",
            "BN" to "আমি এখন একটি ক্লায়েন্ট মিটিংয়ে আছি, শেষ করেই আপনাকে কল ব্যাক করছি।",
            "Banglish" to "Ekhon ektu call e achi, 10 mins por apnake back korchi.",
            "BN" to "ছুটির আবেদনটি অনুমোদন করার জন্য অনেক ধন্যবাদ স্যার।",
            "Banglish" to "Thank you so much for the approval! Emergency hole phone e available achi."
        ),
        "fcommerce" to listOf(
            "BN" to "আসসালামু আলাইকুম! প্রোডাক্টটি ইন-স্টকে আছে। ঢাকার ভেতরে ডেলিভারি চার্জ ৭০ টাকা এবং বাইরে ১৩০ টাকা। অর্ডার করতে আপনার নাম, ঠিকানা ও ফোন নম্বর দিন।",
            "Banglish" to "Assalamu Alaikum! Product ta available ache. Price 1250 TK. Inside Dhaka 70 TK, Outside Dhaka 130 TK delivery charge. Order confirm korte name, address ar phone number din please.",
            "BN" to "জি, আমাদের কাছে সম্পূর্ণ ক্যাশ অন ডেলিভারি (COD) সুবিধা রয়েছে। ডেলিভারি ম্যানের সামনে চেক করে টাকা পরিশোধ করতে পারবেন।",
            "Banglish" to "Ji, full Cash on Delivery available ache. Product hate peye check kore payment korben.",
            "BN" to "ধন্যবাদ! আপনার অর্ডারটি কনফার্ম করা হয়েছে। আগামী ২৪–৪৮ ঘণ্টার মধ্যে ডেলিভারি পেয়ে যাবেন ইনশাআল্লাহ।",
            "Banglish" to "Thank you! Apnar order ti confirm hoyeche. Parcel dispatch hole tracking SMS peye jaben.",
            "BN" to "দুঃখিত, এই প্রোডাক্টটির মূল্য ফিক্সড, তবে ২ পিস একসাথে নিলে ডেলিভারি চার্জ ফ্রি পাবেন!",
            "Banglish" to "Bhaiya price ta fixed, tobe 2 ta nile delivery charge ekdom free paben!",
            "BN" to "ছবিতে যেমন দেখছেন, বাস্তবে কোয়ালিটি তার চেয়েও ভালো হবে—১০০% কোয়ালিটি গ্যারান্টি।",
            "Banglish" to "100% original product, chobi ar real look same thakbe.",
            "BN" to "স্টক খুবই সীমিত! এখনই অর্ডার কনফার্ম করলে আজকের কুরিয়ারে পাঠিয়ে দেওয়া যাবে।",
            "Banglish" to "Limited stock ache! Ekhon confirm korle ajkei courier e diye dibo.",
            "BN" to "আপনার সাইজ কোনটি (M, L, XL)? জানালে আমরা সেরা ফিটটি পাঠিয়ে দেব।",
            "Banglish" to "Apnar size ta janale amra stock check kore confirm korchi.",
            "BN" to "বিকাশ বা নগদে ডেলিভারি চার্জ অগ্রিম দিলে অর্ডারটি দ্রুত প্রসেস করা হবে।",
            "Banglish" to "Outside Dhaka order er jonno shudhu delivery charge ta bKash/Nagad e advance korte hoy."
        ),
        "refusal" to listOf(
            "BN" to "দাওয়াত দেওয়ার জন্য অনেক ধন্যবাদ, কিন্তু আজ পূর্বনির্ধারিত একটি কাজের কারণে আসতে পারছি না। পরের বার অবশ্যই দেখা হবে।",
            "Banglish" to "Dawat dewar jonno thanks bro, kintu ajke bashay ekta kaj pore geche. Next time pakka!",
            "BN" to "আমাকে ভাবার জন্য ধন্যবাদ, তবে এই মুহূর্তে আমার হাতে সময় একটু কম থাকায় দায়িত্বটি নিতে পারছি না।",
            "Banglish" to "Ei muhurte amar schedule ta khub tight, tai eta neya possible hocche na. Sorry!",
            "BN" to "টাকার ব্যাপারটা বুঝতে পারছি, কিন্তু এই মাসে আমার নিজেরও বেশ কিছু খরচ থাকায় সাহায্য করতে পারছি না।",
            "Banglish" to "Bhai sotti bolte ei mashe amar nijer e hat ektu khali, tai loan deya possible hocche na.",
            "BN" to "অফারটির জন্য ধন্যবাদ, তবে এটি এখন আমার পরিকল্পনার সাথে মিলছে না।",
            "Banglish" to "Offer ta valo chilo, tobe apadoto ami eta korchi na.",
            "BN" to "আজ একটু ক্লান্ত লাগছে, বাসায় বিশ্রাম নিলে ভালো হবে। তোমরা এনজয় করো!",
            "Banglish" to "Ajke body ta ektu tired lagche, tomra enjoy koro, ami ajke pass dicchi.",
            "BN" to "দুঃখিত, ফ্যামিলি প্রোগ্রাম থাকায় আজ বের হওয়া সম্ভব হচ্ছে না।",
            "Banglish" to "Sorry dost, ajke family er sathe ber hote hobe, onno ekdin bosi.",
            "BN" to "এই বিষয়ে আমি এখনো সিদ্ধান্ত নিইনি, কিছুদিন ভেবে তারপর জানাব।",
            "Banglish" to "Dekhi chinta kore janabo, ekhon e confirm bolte parchi na.",
            "BN" to "আপনার অনুরোধের জন্য ধন্যবাদ, কিন্তু আমার পক্ষে এই নিয়মের বাইরে যাওয়া সম্ভব নয়।",
            "Banglish" to "Sorry, rules er baire giye eta kora possible na."
        ),
        "relatives" to listOf(
            "BN" to "দোয়া করবেন আংকেল/আন্টি, নিজের পায়ে একটু গুছিয়ে দাঁড়াতেই ভালো খবরটা সবাইকে জানাব ইনশাআল্লাহ।",
            "Banglish" to "Doya korben aunty, valo kichu set holei sobaike age janabo InshaAllah.",
            "BN" to "আলহামদুলিল্লাহ, ভালো আছি। কাজের পাশাপাশি নতুন স্কিল শিখছি—আপনার দোয়াই বড় শক্তি।",
            "Banglish" to "Alhamdulillah valo cholche, nijer moto kore try korchi. Apni kemon achen?",
            "BN" to "বেতন নিয়ে তো তেমন ভাবছি না, আপাতত ভালো অভিজ্ঞতা আর শেখার ওপর গুরুত্ব দিচ্ছি।",
            "Banglish" to "Chole jacche Alhamdulillah, experience ar learning ta ekhon main focus.",
            "BN" to "বিয়েটা তো ভাগ্যের ব্যাপার, সময় হলেই আপনাদের দাওয়াত দিয়ে খাওয়াব!",
            "Banglish" to "Biye to uporwalar hate, time holei apnake sobar age dawat dibo!",
            "BN" to "রেজাল্ট আলহামদুলিল্লাহ সন্তোষজনক হয়েছে, সামনে আরও ভালো করার চেষ্টা করছি।",
            "Banglish" to "Result valo hoyeche, next semester e aro better korar try korchi.",
            "BN" to "হ্যাঁ, কাজের চাপে বাসায় আসা একটু কম হয়, তবে সবসময় সবার খোঁজ রাখি।",
            "Banglish" to "Office er chap ektu beshi thake tai asha hoy na, tobe sobar khoj rakhi.",
            "BN" to "চেহারায় একটু ক্লান্তি কাজের জন্য হতে পারে, তবে শরীর একদম সুস্থ আছে।",
            "Banglish" to "Chinta korben na, ami ekdom fit achi, kajer karone ektu ghum kom hoyeche.",
            "BN" to "সবাই মিলে দোয়া করলে ইনশাআল্লাহ খুব তাড়াতাড়ি ভালো কিছু হবে।",
            "Banglish" to "Apnar kotha mathay rakhlam, dekhi ki kora jay!"
        ),
        "love" to listOf(
            "BN" to "সারাদিনের ব্যস্ততার মাঝে তোমার একটা মেসেজই মনটা ভালো করে দেয়।",
            "Banglish" to "Saradin jotoi busy thaki, tomar ekta text e sob tired vab kete jay.",
            "BN" to "ঠিকমতো খাওয়া-দাওয়া করেছ তো? নিজের যত্ন নিও প্লিজ।",
            "Banglish" to "Khawa dawa korcho thikmoto? Nijer kheyal rekho kintu.",
            "BN" to "তোমার সাথে কথা বললে সময় যে কখন চলে যায় টেরই পাই না।",
            "Banglish" to "Tomar sathe kotha bolle time kothay diye jay bujhtei pari na.",
            "BN" to "আজকে তোমাকে অনেক মিস করছি, কবে দেখা হবে আমাদের?",
            "Banglish" to "Ajke tomake onek miss korchi, kobe dekha korba bolo?",
            "BN" to "ভালোবাসি কথাটা হয়তো প্রতিদিন বলা হয় না, কিন্তু তুমিই আমার সবচেয়ে শান্তির জায়গা।",
            "Banglish" to "Tumi pase thakle onno kichu niye ar chinta korte hoy na.",
            "BN" to "মন খারাপ থাকলে আমাকে বলো, চুপ করে থেকো না। আমি তো আছিই।",
            "Banglish" to "Mon kharap hole amake bolo, ami shob somoy tomar pashei achi.",
            "BN" to "শুভ রাত্রি! সুন্দর ঘুম হোক, কাল সকালে আবার কথা হবে।",
            "Banglish" to "Good night! Valo kore ghumao, sokale kotha hobe.",
            "BN" to "বাসায় পৌঁছেই আমাকে একটা মেসেজ দিও কিন্তু, চিন্তা হয়।",
            "Banglish" to "Basha e pouchai amake ekta text dio kintu, wait korchi."
        ),
        "eid" to listOf(
            "BN" to "ঈদ মোবারক! আপনার ও আপনার পরিবারের সবার জীবনে বয়ে আসুক অনাবিল শান্তি ও আনন্দ।",
            "Banglish" to "Eid Mubarak! Allah apnake ar apnar family ke shob somoy khushi rakhuk.",
            "BN" to "ঈদ মোবারক বন্ধু! সেলামী কিন্তু রেডি রাখিস, দেখা হচ্ছে খুব তাড়াতাড়ি!",
            "Banglish" to "Eid Mubarak bro! Salami kintu bkash kore dis, wait korchi!",
            "BN" to "শুভ নববর্ষ! নতুন বছরের প্রতিটি দিন হোক আনন্দ, সুস্বাস্থ্য আর সাফল্যে ভরা।",
            "Banglish" to "Shubho Noboborsho! Notun bochor ta onek valo katuk sobar.",
            "BN" to "শারদীয় দুর্গাপূজার আন্তরিক শুভেচ্ছা ও ভালোবাসা। সবার জীবন আলোকিত হোক।",
            "Banglish" to "Sharodiya Durga Pujar onek shubhecha! Pujo khub enjoy koro.",
            "BN" to "ঈদের ছুটিতে বাসায় সবার সাথে সুন্দর সময় কাটুক—এই দোয়া রইল।",
            "Banglish" to "Eid er chuti te family er sathe best time katan, Eid Mubarak!",
            "BN" to "আমাদের পেজের পক্ষ থেকে সবাইকে জানাই পবিত্র ঈদুল ফিতরের শুভেচ্ছা!",
            "Banglish" to "Eid Mubarak! Amader shop theke apnar jonno roilo special Eid greeting.",
            "BN" to "জুম্মা মোবারক! আজকের দিনটি আপনার জন্য রহমত ও বরকতময় হোক।",
            "Banglish" to "Jumma Mubarak! Doya korben sobar jonno.",
            "BN" to "বিজয় দিবসের শুভেচ্ছা! গর্বিত বাংলাদেশের প্রতিটি মানুষ ভালো থাকুক।",
            "Banglish" to "Happy Victory Day! Shobai mile shundor Bangladesh gori."
        ),
        "birthday" to listOf(
            "BN" to "শুভ জন্মদিন! আগামী দিনগুলো তোমার স্বপ্ন পূরণের পথে আরও উজ্জ্বল হোক।",
            "Banglish" to "Happy Birthday! Notun bochor ta life er best chapter hok.",
            "BN" to "শুভ জন্মদিন ভাই! পার্টি কোথায় হচ্ছে আর ট্রিট কবে দিচ্ছিস?",
            "Banglish" to "Happy Birthday bro! Treat na dile kintu ajke chhara nei!",
            "BN" to "অভিনন্দন! আপনার এই সাফল্যে আমরা সবাই ভীষণ আনন্দিত ও গর্বিত।",
            "Banglish" to "Congratulations! Tomar ei achievement er jonno onek proud lagche.",
            "BN" to "নতুন চাকরির জন্য অনেক অনেক শুভকামনা! ক্যারিয়ার আরও এগিয়ে যাক।",
            "Banglish" to "Congrats on the new job! Best wishes for this awesome journey.",
            "BN" to "শুভ বিবাহবার্ষিকী! আপনাদের ভালোবাসা ও বন্ধন চিরস্থায়ী হোক।",
            "Banglish" to "Happy Anniversary! Duijoner bondhon aro valo thakuk shob somoy.",
            "BN" to "তোমার হাসিটা সবসময় এমনই থাকুক—অনেক শুভকামনা জন্মদিনে।",
            "Banglish" to "Many many happy returns of the day! Stay blessed always.",
            "BN" to "পরীক্ষায় দারুণ রেজাল্টের জন্য প্রাণঢালা অভিনন্দন!",
            "Banglish" to "Darun result korcho! Party to banta hai.",
            "BN" to "সুস্থ হয়ে তাড়াতাড়ি ফিরে এসো, তোমার জন্য অনেক দোয়া রইল।",
            "Banglish" to "Get well soon! Taratari sustho hoye jao."
        ),
        "friends" to listOf(
            "BN" to "কী অবস্থা দোস্ত? বহুদিন আড্ডা হয় না, আজ সন্ধ্যায় চা খাওয়া যাক?",
            "Banglish" to "Ki obostha mamu? Onekdin cha khawa hoy na, ajke bikale ber hobi?",
            "BN" to "তুই তো দেখছি পুরো সেলিব্রিটি হয়ে গেছিস, মেসেজের রিপ্লাইও পাওয়া যায় না!",
            "Banglish" to "Kire bhai, celebrity hoye geli naki? Dekhai to pawa jay na!",
            "BN" to "চল ভাই, আজকে কোনো প্ল্যান না ভেবেই একটু ঘুরে আসি।",
            "Banglish" to "Cholo ajke kothaw theke ghurte jai, bashay bose bore hoye gelam.",
            "BN" to "হা হা! তোর সেন্স অফ হিউমারের কোনো তুলনা নেই।",
            "Banglish" to "Haha tui pariso bhai! Eta best chilo.",
            "BN" to "চিন্তা করিস না, আমি তোর পাশে আছি। যা হয় দেখা যাবে!",
            "Banglish" to "Chill kor dost, ami achi to, sob thik hoye jabe.",
            "BN" to "আমাকে ১০ মিনিট দে, রেডি হয়েই নিচে নামছি।",
            "Banglish" to "Bro just 10 mins, ready hoyei ber hocchi.",
            "BN" to "তুই ঠিকই বলেছিলি, আমারই আগে শোনা উচিত ছিল।",
            "Banglish" to "Tui thik e bolsili, tor kotha shuna uchit chilo.",
            "BN" to "রাতের ডিনারটা কি বাইরে করা যায় আজ?",
            "Banglish" to "Ajke ki baire kothaw kacchi ba biriyani khawa jay?"
        ),
        "networking" to listOf(
            "BN" to "আসসালামু আলাইকুম, আপনার সময় দেওয়ার জন্য অনেক ধন্যবাদ। সংযুক্ত হতে পেরে খুব ভালো লাগল।",
            "Banglish" to "Hi, apnar sathe connect hote pere khub valo laglo. Looking forward to collaborating!",
            "BN" to "গতকালের আলোচনার সূত্র ধরে একটু ফলো-আপ করছি—আপনার সুবিধামতো সময়ে জানালে উপকৃত হব।",
            "Banglish" to "Just following up on our previous message—let me know when is a good time to chat.",
            "BN" to "আমি আমার সিভি ও পোর্টফোলিও সংযুক্ত করে দিয়েছি। আপনার মূল্যবান মতামতের অপেক্ষায় রইলাম।",
            "Banglish" to "Amake consider korar jonno dhonnobad. Portfolio ar CV share korechi.",
            "BN" to "আপনার কাজের প্রশংসা অনেক শুনেছি, সুযোগ হলে আপনার অভিজ্ঞতা থেকে কিছু শিখতে চাই।",
            "Banglish" to "Apnar kaj gulo dekhe onek inspire hoyechi, opportunity hole kichu guidance nite chai.",
            "BN" to "মিটিংয়ের জন্য ধন্যবাদ। আজকের গুরুত্বপূর্ণ পয়েন্টগুলো নিচে সংক্ষেপে তুলে ধরলাম।",
            "Banglish" to "Thanks for the great discussion! Here is a quick recap of our next steps.",
            "BN" to "প্রজেক্টের প্রপোজালটি প্রস্তুত আছে, আপনি চাইলে আজই শেয়ার করতে পারি।",
            "Banglish" to "Proposal ta ready ache, apni bolle ekhon e pathiye dichi.",
            "BN" to "আপনার দ্রুত উত্তরের জন্য আন্তরিক কৃতজ্ঞতা।",
            "Banglish" to "Thank you for the prompt response!",
            "BN" to "আশা করি ভবিষ্যতে কোনো প্রজেক্টে একসাথে কাজ করার সুযোগ পাব।",
            "Banglish" to "Hope we can work together on something exciting soon!"
        )
    )

    val allTemplates: List<OfflineTemplate> by lazy {
        val result = mutableListOf<OfflineTemplate>()
        var idx = 1
        categories.forEach { (catId, bnName, enName) ->
            val items = rawByCategory[catId].orEmpty()
            items.forEach { (lang, text) ->
                result.add(
                    OfflineTemplate(
                        id = "tpl_$idx",
                        categoryId = catId,
                        categoryBn = bnName,
                        categoryEn = enName,
                        language = lang,
                        text = text
                    )
                )
                idx++
            }
        }
        result
    }
}
