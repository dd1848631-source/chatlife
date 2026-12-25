package com.example.ui.i18n

import com.example.data.model.AppLanguage

private fun localizedPack(
    tagline: String,
    tabChats: String,
    tabGroups: String,
    tabReels: String,
    tabCustomize: String,
    tabProfile: String,
    searchChats: String,
    typeMessage: String,
    send: String,
    save: String,
    cancel: String,
    close: String,
    settings: String,
    language: String,
    profile: String,
    logout: String,
    privacySecurity: String,
    themeStore: String,
    fontStore: String,
    voiceCall: String,
    videoCall: String,
    postReel: String,
    comments: String,
    shareReel: String,
    reelSave: String,
    reelDownload: String,
    reelSpeed: String,
    reelFollow: String,
    reelFollowing: String,
    reelFeedForYou: String,
    reelFeedSaved: String,
    getStarted: String = EnglishStrings.getStarted,
    signIn: String = EnglishStrings.signIn,
    keyboardFont: String = EnglishStrings.keyboardFont
): AppStrings = EnglishStrings.copy(
    tagline = tagline,
    tabChats = tabChats,
    tabGroups = tabGroups,
    tabReels = tabReels,
    tabCustomize = tabCustomize,
    tabProfile = tabProfile,
    searchChats = searchChats,
    typeMessage = typeMessage,
    send = send,
    save = save,
    cancel = cancel,
    close = close,
    settings = settings,
    language = language,
    profile = profile,
    logout = logout,
    privacySecurity = privacySecurity,
    themeStore = themeStore,
    fontStore = fontStore,
    voiceCall = voiceCall,
    videoCall = videoCall,
    reelsTitle = tabReels,
    postReel = postReel,
    comments = comments,
    shareReel = shareReel,
    reelSave = reelSave,
    reelDownload = reelDownload,
    reelSpeed = reelSpeed,
    reelFollow = reelFollow,
    reelFollowing = reelFollowing,
    reelFeedForYou = reelFeedForYou,
    reelFeedSaved = reelFeedSaved,
    getStarted = getStarted,
    signIn = signIn,
    keyboardFont = keyboardFont
)

fun worldStringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.HI -> HindiStrings

    AppLanguage.ES -> localizedPack(
        tagline = "Tu Chat, Tu Estilo.", tabChats = "Chats", tabGroups = "Grupos", tabReels = "Reels",
        tabCustomize = "Estilo", tabProfile = "Perfil", searchChats = "Buscar chats...",
        typeMessage = "Mensaje...", send = "Enviar", save = "Guardar", cancel = "Cancelar", close = "Cerrar",
        settings = "Ajustes", language = "Idioma", profile = "Perfil", logout = "Cerrar sesión",
        privacySecurity = "Privacidad y Seguridad", themeStore = "Temas", fontStore = "Fuentes",
        voiceCall = "Llamada", videoCall = "Videollamada", postReel = "Subir Reel", comments = "Comentarios",
        shareReel = "Compartir", reelSave = "Guardar", reelDownload = "Descargar", reelSpeed = "Velocidad",
        reelFollow = "Seguir", reelFollowing = "Siguiendo", reelFeedForYou = "Para ti", reelFeedSaved = "Guardados",
        getStarted = "Comenzar", signIn = "Iniciar sesión", keyboardFont = "Fuente del teclado"
    )
    AppLanguage.FR -> localizedPack(
        tagline = "Votre Chat, Votre Vibe.", tabChats = "Chats", tabGroups = "Groupes", tabReels = "Reels",
        tabCustomize = "Vibe", tabProfile = "Profil", searchChats = "Rechercher...",
        typeMessage = "Message...", send = "Envoyer", save = "Enregistrer", cancel = "Annuler", close = "Fermer",
        settings = "Paramètres", language = "Langue", profile = "Profil", logout = "Déconnexion",
        privacySecurity = "Confidentialité", themeStore = "Thèmes", fontStore = "Polices",
        voiceCall = "Appel vocal", videoCall = "Appel vidéo", postReel = "Publier", comments = "Commentaires",
        shareReel = "Partager", reelSave = "Enregistrer", reelDownload = "Télécharger", reelSpeed = "Vitesse",
        reelFollow = "Suivre", reelFollowing = "Abonné", reelFeedForYou = "Pour vous", reelFeedSaved = "Enregistrés",
        getStarted = "Commencer", signIn = "Se connecter", keyboardFont = "Police du clavier"
    )
    AppLanguage.DE -> localizedPack(
        tagline = "Dein Chat, Dein Vibe.", tabChats = "Chats", tabGroups = "Gruppen", tabReels = "Reels",
        tabCustomize = "Design", tabProfile = "Profil", searchChats = "Chats suchen...",
        typeMessage = "Nachricht...", send = "Senden", save = "Speichern", cancel = "Abbrechen", close = "Schließen",
        settings = "Einstellungen", language = "Sprache", profile = "Profil", logout = "Abmelden",
        privacySecurity = "Datenschutz", themeStore = "Themes", fontStore = "Schriften",
        voiceCall = "Anruf", videoCall = "Videoanruf", postReel = "Reel posten", comments = "Kommentare",
        shareReel = "Teilen", reelSave = "Speichern", reelDownload = "Download", reelSpeed = "Tempo",
        reelFollow = "Folgen", reelFollowing = "Gefolgt", reelFeedForYou = "Für dich", reelFeedSaved = "Gespeichert",
        getStarted = "Loslegen", signIn = "Anmelden", keyboardFont = "Tastaturschrift"
    )
    AppLanguage.PT -> localizedPack(
        tagline = "Seu Chat, Sua Vibe.", tabChats = "Chats", tabGroups = "Grupos", tabReels = "Reels",
        tabCustomize = "Estilo", tabProfile = "Perfil", searchChats = "Pesquisar...",
        typeMessage = "Mensagem...", send = "Enviar", save = "Salvar", cancel = "Cancelar", close = "Fechar",
        settings = "Configurações", language = "Idioma", profile = "Perfil", logout = "Sair",
        privacySecurity = "Privacidade", themeStore = "Temas", fontStore = "Fontes",
        voiceCall = "Chamada", videoCall = "Vídeo", postReel = "Postar Reel", comments = "Comentários",
        shareReel = "Compartilhar", reelSave = "Salvar", reelDownload = "Baixar", reelSpeed = "Velocidade",
        reelFollow = "Seguir", reelFollowing = "Seguindo", reelFeedForYou = "Para você", reelFeedSaved = "Salvos",
        getStarted = "Começar", signIn = "Entrar", keyboardFont = "Fonte do teclado"
    )
    AppLanguage.IT -> localizedPack(
        tagline = "La Tua Chat, Il Tuo Stile.", tabChats = "Chat", tabGroups = "Gruppi", tabReels = "Reel",
        tabCustomize = "Stile", tabProfile = "Profilo", searchChats = "Cerca...",
        typeMessage = "Messaggio...", send = "Invia", save = "Salva", cancel = "Annulla", close = "Chiudi",
        settings = "Impostazioni", language = "Lingua", profile = "Profilo", logout = "Esci",
        privacySecurity = "Privacy", themeStore = "Temi", fontStore = "Font",
        voiceCall = "Chiamata", videoCall = "Videochiamata", postReel = "Pubblica", comments = "Commenti",
        shareReel = "Condividi", reelSave = "Salva", reelDownload = "Scarica", reelSpeed = "Velocità",
        reelFollow = "Segui", reelFollowing = "Seguito", reelFeedForYou = "Per te", reelFeedSaved = "Salvati",
        getStarted = "Inizia", signIn = "Accedi"
    )
    AppLanguage.RU -> localizedPack(
        tagline = "Твой Чат, Твой Вайб.", tabChats = "Чаты", tabGroups = "Группы", tabReels = "Reels",
        tabCustomize = "Темы", tabProfile = "Профиль", searchChats = "Поиск чатов...",
        typeMessage = "Сообщение...", send = "Отправить", save = "Сохранить", cancel = "Отмена", close = "Закрыть",
        settings = "Настройки", language = "Язык", profile = "Профиль", logout = "Выйти",
        privacySecurity = "Приватность", themeStore = "Темы", fontStore = "Шрифты",
        voiceCall = "Аудиозвонок", videoCall = "Видеозвонок", postReel = "Выложить", comments = "Комментарии",
        shareReel = "Поделиться", reelSave = "Сохранить", reelDownload = "Скачать", reelSpeed = "Скорость",
        reelFollow = "Подписаться", reelFollowing = "Подписан", reelFeedForYou = "Для вас", reelFeedSaved = "Сохранённые",
        getStarted = "Начать", signIn = "Войти"
    )
    AppLanguage.AR -> localizedPack(
        tagline = "دردشتك، أسلوبك.", tabChats = "الدردشات", tabGroups = "المجموعات", tabReels = "ريلز",
        tabCustomize = "الثيم", tabProfile = "الملف", searchChats = "بحث...",
        typeMessage = "رسالة...", send = "إرسال", save = "حفظ", cancel = "إلغاء", close = "إغلاق",
        settings = "الإعدادات", language = "اللغة", profile = "الملف الشخصي", logout = "تسجيل الخروج",
        privacySecurity = "الخصوصية والأمان", themeStore = "متجر الثيمات", fontStore = "متجر الخطوط",
        voiceCall = "مكالمة صوتية", videoCall = "مكالمة فيديو", postReel = "نشر ريلز", comments = "التعليقات",
        shareReel = "مشاركة", reelSave = "حفظ", reelDownload = "تنزيل", reelSpeed = "السرعة",
        reelFollow = "متابعة", reelFollowing = "متابَع", reelFeedForYou = "لك", reelFeedSaved = "المحفوظات",
        getStarted = "ابدأ", signIn = "تسجيل الدخول", keyboardFont = "خط لوحة المفاتيح"
    )
    AppLanguage.BN -> localizedPack(
        tagline = "আপনার চ্যাট, আপনার ভাইব।", tabChats = "চ্যাট", tabGroups = "গ্রুপ", tabReels = "রিলস",
        tabCustomize = "থিম", tabProfile = "প্রোফাইল", searchChats = "চ্যাট খুঁজুন...",
        typeMessage = "বার্তা লিখুন...", send = "পাঠান", save = "সেভ", cancel = "বাতিল", close = "বন্ধ করুন",
        settings = "সেটিংস", language = "ভাষা", profile = "প্রোফাইল", logout = "লগ আউট",
        privacySecurity = "গোপনীয়তা", themeStore = "থিম স্টোর", fontStore = "ফন্ট স্টোর",
        voiceCall = "ভয়েস কল", videoCall = "ভিডিও কল", postReel = "রিল পোস্ট", comments = "মন্তব্য",
        shareReel = "শেয়ার", reelSave = "সেভ", reelDownload = "ডাউনলোড", reelSpeed = "গতি",
        reelFollow = "ফলো", reelFollowing = "ফলোয়িং", reelFeedForYou = "আপনার জন্য", reelFeedSaved = "সেভ করা",
        getStarted = "শুরু করুন", signIn = "সাইন ইন"
    )
    AppLanguage.MR -> localizedPack(
        tagline = "तुमची चॅट, तुमचा अंदाज.", tabChats = "चॅट्स", tabGroups = "ग्रुप्स", tabReels = "रील्स",
        tabCustomize = "थीम", tabProfile = "प्रोफाइल", searchChats = "चॅट शोधा...",
        typeMessage = "संदेश लिहा...", send = "पाठवा", save = "जतन करा", cancel = "रद्द", close = "बंद करा",
        settings = "सेटिंग्ज", language = "भाषा", profile = "प्रोफाइल", logout = "लॉग आउट",
        privacySecurity = "गोपनीयता", themeStore = "थीम स्टोअर", fontStore = "फॉन्ट स्टोअर",
        voiceCall = "व्हॉइस कॉल", videoCall = "व्हिडिओ कॉल", postReel = "रील पोस्ट करा", comments = "कमेंट्स",
        shareReel = "शेअर", reelSave = "सेव्ह", reelDownload = "डाउनलोड", reelSpeed = "गती",
        reelFollow = "फॉलो", reelFollowing = "फॉलोइंग", reelFeedForYou = "तुमच्यासाठी", reelFeedSaved = "सेव्ह केलेले",
        getStarted = "सुरू करा", signIn = "साइन इन"
    )
    AppLanguage.TA -> localizedPack(
        tagline = "உங்கள் அரட்டை, உங்கள் வைப்.", tabChats = "அரட்டை", tabGroups = "குழுக்கள்", tabReels = "ரீல்ஸ்",
        tabCustomize = "தீம்", tabProfile = "சுயவிவரம்", searchChats = "தேடு...",
        typeMessage = "செய்தி...", send = "அனுப்பு", save = "சேமி", cancel = "ரத்து", close = "மூடு",
        settings = "அமைப்புகள்", language = "மொழி", profile = "சுயவிவரம்", logout = "வெளியேறு",
        privacySecurity = "தனியுரிமை", themeStore = "தீம் ஸ்டோர்", fontStore = "எழுத்துரு",
        voiceCall = "குரல் அழைப்பு", videoCall = "வீடியோ அழைப்பு", postReel = "ரீல் இடு", comments = "கருத்துகள்",
        shareReel = "பகிர்", reelSave = "சேமி", reelDownload = "பதிவிறக்கு", reelSpeed = "வேகம்",
        reelFollow = "பின்தொடர்", reelFollowing = "பின்தொடர்கிறது", reelFeedForYou = "உங்களுக்காக", reelFeedSaved = "சேமித்தவை",
        getStarted = "தொடங்கு", signIn = "உள்நுழை"
    )
    AppLanguage.TE -> localizedPack(
        tagline = "మీ చాట్, మీ వైబ్.", tabChats = "చాట్స్", tabGroups = "గ్రూప్స్", tabReels = "రీల్స్",
        tabCustomize = "థీమ్", tabProfile = "ప్రొఫైల్", searchChats = "వెతకండి...",
        typeMessage = "సందేశం...", send = "పంపు", save = "సేవ్", cancel = "రద్దు", close = "మూసివేయి",
        settings = "సెట్టింగ్స్", language = "భాష", profile = "ప్రొఫైల్", logout = "లాగ్ అవుట్",
        privacySecurity = "గోప్యత", themeStore = "థీమ్ స్టోర్", fontStore = "ఫాంట్ స్టోర్",
        voiceCall = "వాయిస్ కాల్", videoCall = "వీడియో కాల్", postReel = "రీల్ పోస్ట్", comments = "కామెంట్స్",
        shareReel = "షేర్", reelSave = "సేవ్", reelDownload = "డౌన్‌లోడ్", reelSpeed = "వేగం",
        reelFollow = "ఫాలో", reelFollowing = "ఫాలోయింగ్", reelFeedForYou = "మీ కోసం", reelFeedSaved = "సేవ్ చేసినవి",
        getStarted = "ప్రారంభించండి", signIn = "సైన్ ఇన్"
    )
    AppLanguage.GU -> localizedPack(
        tagline = "તમારી ચેટ, તમારો અંદાજ.", tabChats = "ચેટ્સ", tabGroups = "ગ્રુપ્સ", tabReels = "રીલ્સ",
        tabCustomize = "થીમ", tabProfile = "પ્રોફાઇલ", searchChats = "શોધો...",
        typeMessage = "મેસેજ...", send = "મોકલો", save = "સેવ", cancel = "રદ કરો", close = "બંધ કરો",
        settings = "સેટિંગ્સ", language = "ભાષા", profile = "પ્રોફાઇલ", logout = "લૉગ આઉટ",
        privacySecurity = "પ્રાઇવસી", themeStore = "થીમ સ્ટોર", fontStore = "ફોન્ટ સ્ટોર",
        voiceCall = "વોઇસ કોલ", videoCall = "વીડિયો કોલ", postReel = "રીલ પોસ્ટ", comments = "કોમેન્ટ્સ",
        shareReel = "શેર", reelSave = "સેવ", reelDownload = "ડાઉનલોડ", reelSpeed = "સ્પીડ",
        reelFollow = "ફોલો", reelFollowing = "ફોલોઇંગ", reelFeedForYou = "તમારા માટે", reelFeedSaved = "સેવ કરેલ",
        getStarted = "શરૂ કરો", signIn = "સાઇન ઇન"
    )
    AppLanguage.PA -> localizedPack(
        tagline = "ਤੁਹਾਡੀ ਚੈਟ, ਤੁਹਾਡਾ ਅੰਦਾਜ਼।", tabChats = "ਚੈਟ", tabGroups = "ਗਰੁੱਪ", tabReels = "ਰੀਲਸ",
        tabCustomize = "ਥੀਮ", tabProfile = "ਪ੍ਰੋਫਾਈਲ", searchChats = "ਖੋਜੋ...",
        typeMessage = "ਸੁਨੇਹਾ...", send = "ਭੇਜੋ", save = "ਸੇਵ", cancel = "ਰੱਦ ਕਰੋ", close = "ਬੰਦ ਕਰੋ",
        settings = "ਸੈਟਿੰਗਾਂ", language = "ਭਾਸ਼ਾ", profile = "ਪ੍ਰੋਫਾਈਲ", logout = "ਲੌਗ ਆਉਟ",
        privacySecurity = "ਪ੍ਰਾਈਵੇਸੀ", themeStore = "ਥੀਮ ਸਟੋਰ", fontStore = "ਫੌਂਟ ਸਟੋਰ",
        voiceCall = "ਵੌਇਸ ਕਾਲ", videoCall = "ਵੀਡੀਓ ਕਾਲ", postReel = "ਰੀਲ ਪੋਸਟ", comments = "ਕਮੈਂਟਸ",
        shareReel = "ਸ਼ੇਅਰ", reelSave = "ਸੇਵ", reelDownload = "ਡਾਊਨਲੋਡ", reelSpeed = "ਸਪੀਡ",
        reelFollow = "ਫੋਲੋ", reelFollowing = "ਫੋਲੋਇੰਗ", reelFeedForYou = "ਤੁਹਾਡੇ ਲਈ", reelFeedSaved = "ਸੇਵ ਕੀਤੇ",
        getStarted = "ਸ਼ੁਰੂ ਕਰੋ", signIn = "ਸਾਈਨ ਇਨ"
    )
    AppLanguage.KN -> localizedPack(
        tagline = "ನಿಮ್ಮ ಚಾಟ್, ನಿಮ್ಮ ವೈಬ್.", tabChats = "ಚಾಟ್", tabGroups = "ಗುಂಪುಗಳು", tabReels = "ರೀಲ್ಸ್",
        tabCustomize = "ಥೀಮ್", tabProfile = "ಪ್ರೊಫೈಲ್", searchChats = "ಹುಡುಕಿ...",
        typeMessage = "ಸಂದೇಶ...", send = "ಕಳುಹಿಸಿ", save = "ಉಳಿಸಿ", cancel = "ರದ್ದು", close = "ಮುಚ್ಚಿ",
        settings = "ಸೆಟ್ಟಿಂಗ್ಸ್", language = "ಭಾಷೆ", profile = "ಪ್ರೊಫೈಲ್", logout = "ಲಾಗ್ ಔಟ್",
        privacySecurity = "ಗೌಪ್ಯತೆ", themeStore = "ಥೀಮ್ ಸ್ಟೋರ್", fontStore = "ಫಾಂಟ್ ಸ್ಟೋರ್",
        voiceCall = "ಧ್ವನಿ ಕರೆ", videoCall = "ವೀಡಿಯೊ ಕರೆ", postReel = "ರೀಲ್ ಹಾಕಿ", comments = "ಕಾಮೆಂಟ್ಸ್",
        shareReel = "ಹಂಚಿಕೊಳ್ಳಿ", reelSave = "ಉಳಿಸಿ", reelDownload = "ಡೌನ್‌ಲೋಡ್", reelSpeed = "ವೇಗ",
        reelFollow = "ಫಾಲೋ", reelFollowing = "ಫಾಲೋಯಿಂಗ್", reelFeedForYou = "ನಿಮಗಾಗಿ", reelFeedSaved = "ಉಳಿಸಿದವು"
    )
    AppLanguage.ML -> localizedPack(
        tagline = "നിങ്ങളുടെ ചാറ്റ്, നിങ്ങളുടെ വൈബ്.", tabChats = "ചാറ്റുകൾ", tabGroups = "ഗ്രൂപ്പുകൾ", tabReels = "റീൽസ്",
        tabCustomize = "തീം", tabProfile = "പ്രൊഫൈൽ", searchChats = "തിരയുക...",
        typeMessage = "സന്ദേശം...", send = "അയയ്ക്കുക", save = "സേവ്", cancel = "റദ്ദാക്കുക", close = "അടയ്ക്കുക",
        settings = "ക്രമീകരണങ്ങൾ", language = "ഭാഷ", profile = "പ്രൊഫൈൽ", logout = "ലോഗൗട്ട്",
        privacySecurity = "സ്വകാര്യത", themeStore = "തീം സ്റ്റോർ", fontStore = "ഫോണ്ട് സ്റ്റോർ",
        voiceCall = "വോയ്സ് കോൾ", videoCall = "വീഡിയോ കോൾ", postReel = "റീൽ പോസ്റ്റ്", comments = "കമന്റുകൾ",
        shareReel = "പങ്കിടുക", reelSave = "സേവ്", reelDownload = "ഡൗൺലോഡ്", reelSpeed = "വേഗത",
        reelFollow = "ഫോളോ", reelFollowing = "ഫോളോയിംഗ്", reelFeedForYou = "നിങ്ങൾക്കായി", reelFeedSaved = "സേവ് ചെയ്തവ"
    )
    AppLanguage.UR -> localizedPack(
        tagline = "آپ کی چیٹ، آپ کا انداز۔", tabChats = "چیٹس", tabGroups = "گروپس", tabReels = "ریلز",
        tabCustomize = "تھیم", tabProfile = "پروفائل", searchChats = "تلاش کریں...",
        typeMessage = "پیغام...", send = "بھیجیں", save = "محفوظ کریں", cancel = "منسوخ", close = "بند کریں",
        settings = "ترتیبات", language = "زبان", profile = "پروفائل", logout = "لاگ آؤٹ",
        privacySecurity = "رازداری", themeStore = "تھیم اسٹور", fontStore = "فونٹ اسٹور",
        voiceCall = "وائس کال", videoCall = "ویڈیو کال", postReel = "ریل پوسٹ", comments = "تبصرے",
        shareReel = "شیئر", reelSave = "محفوظ", reelDownload = "ڈاؤن لوڈ", reelSpeed = "رفتار",
        reelFollow = "فالو", reelFollowing = "فالوونگ", reelFeedForYou = "آپ کے لیے", reelFeedSaved = "محفوظ شدہ",
        getStarted = "شروع کریں", signIn = "لاگ ان"
    )
    AppLanguage.NE -> localizedPack(
        tagline = "तपाईंको च्याट, तपाईंको भाइब।", tabChats = "च्याट", tabGroups = "ग्रुप", tabReels = "रिल्स",
        tabCustomize = "थिम", tabProfile = "प्रोफाइल", searchChats = "खोज्नुहोस्...",
        typeMessage = "सन्देश...", send = "पठाउनुहोस्", save = "सेभ", cancel = "रद्द", close = "बन्द गर्नुहोस्",
        settings = "सेटिङ्स", language = "भाषा", profile = "प्रोफाइल", logout = "लग आउट",
        privacySecurity = "गोपनीयता", themeStore = "थिम स्टोर", fontStore = "फन्ट स्टोर",
        voiceCall = "भ्वाइस कल", videoCall = "भिडियो कल", postReel = "रिल पोस्ट", comments = "कमेन्ट",
        shareReel = "सेयर", reelSave = "सेभ", reelDownload = "डाउनलोड", reelSpeed = "गति",
        reelFollow = "फलो", reelFollowing = "फलोइङ", reelFeedForYou = "तपाईंको लागि", reelFeedSaved = "सेभ गरिएका"
    )
    AppLanguage.ZH, AppLanguage.ZH_TW -> localizedPack(
        tagline = "你的聊天，你的风格。", tabChats = "聊天", tabGroups = "群组", tabReels = "短视频",
        tabCustomize = "主题", tabProfile = "我的", searchChats = "搜索聊天...",
        typeMessage = "输入消息...", send = "发送", save = "保存", cancel = "取消", close = "关闭",
        settings = "设置", language = "语言", profile = "个人资料", logout = "退出登录",
        privacySecurity = "隐私与安全", themeStore = "主题商店", fontStore = "字体商店",
        voiceCall = "语音通话", videoCall = "视频通话", postReel = "发布", comments = "评论",
        shareReel = "分享", reelSave = "收藏", reelDownload = "下载", reelSpeed = "倍速",
        reelFollow = "关注", reelFollowing = "已关注", reelFeedForYou = "推荐", reelFeedSaved = "已收藏",
        getStarted = "开始使用", signIn = "登录", keyboardFont = "键盘字体"
    )
    AppLanguage.JA -> localizedPack(
        tagline = "あなたのチャット、あなたのバイブ。", tabChats = "チャット", tabGroups = "グループ", tabReels = "リール",
        tabCustomize = "テーマ", tabProfile = "プロフィール", searchChats = "検索...",
        typeMessage = "メッセージ...", send = "送信", save = "保存", cancel = "キャンセル", close = "閉じる",
        settings = "設定", language = "言語", profile = "プロフィール", logout = "ログアウト",
        privacySecurity = "プライバシー", themeStore = "テーマストア", fontStore = "フォントストア",
        voiceCall = "音声通話", videoCall = "ビデオ通話", postReel = "投稿", comments = "コメント",
        shareReel = "シェア", reelSave = "保存", reelDownload = "保存DL", reelSpeed = "速度",
        reelFollow = "フォロー", reelFollowing = "フォロー中", reelFeedForYou = "おすすめ", reelFeedSaved = "保存済み",
        getStarted = "はじめる", signIn = "ログイン"
    )
    AppLanguage.KO -> localizedPack(
        tagline = "당신의 채팅, 당신의 바이브.", tabChats = "채팅", tabGroups = "그룹", tabReels = "릴스",
        tabCustomize = "테마", tabProfile = "프로필", searchChats = "검색...",
        typeMessage = "메시지...", send = "보내기", save = "저장", cancel = "취소", close = "닫기",
        settings = "설정", language = "언어", profile = "프로필", logout = "로그아웃",
        privacySecurity = "개인정보", themeStore = "테마 스토어", fontStore = "폰트 스토어",
        voiceCall = "음성 통화", videoCall = "영상 통화", postReel = "올리기", comments = "댓글",
        shareReel = "공유", reelSave = "저장", reelDownload = "다운로드", reelSpeed = "배속",
        reelFollow = "팔로우", reelFollowing = "팔로잉", reelFeedForYou = "추천", reelFeedSaved = "저장됨",
        getStarted = "시작하기", signIn = "로그인"
    )
    AppLanguage.ID, AppLanguage.MS -> localizedPack(
        tagline = "Chat Kamu, Vibe Kamu.", tabChats = "Chat", tabGroups = "Grup", tabReels = "Reels",
        tabCustomize = "Vibe", tabProfile = "Profil", searchChats = "Cari chat...",
        typeMessage = "Pesan...", send = "Kirim", save = "Simpan", cancel = "Batal", close = "Tutup",
        settings = "Pengaturan", language = "Bahasa", profile = "Profil", logout = "Keluar",
        privacySecurity = "Privasi", themeStore = "Tema", fontStore = "Font",
        voiceCall = "Panggilan", videoCall = "Video Call", postReel = "Unggah", comments = "Komentar",
        shareReel = "Bagikan", reelSave = "Simpan", reelDownload = "Unduh", reelSpeed = "Kecepatan",
        reelFollow = "Ikuti", reelFollowing = "Mengikuti", reelFeedForYou = "Untukmu", reelFeedSaved = "Tersimpan",
        getStarted = "Mulai", signIn = "Masuk"
    )
    AppLanguage.TR -> localizedPack(
        tagline = "Senin Sohbetin, Senin Tarzın.", tabChats = "Sohbet", tabGroups = "Gruplar", tabReels = "Reels",
        tabCustomize = "Tema", tabProfile = "Profil", searchChats = "Ara...",
        typeMessage = "Mesaj...", send = "Gönder", save = "Kaydet", cancel = "İptal", close = "Kapat",
        settings = "Ayarlar", language = "Dil", profile = "Profil", logout = "Çıkış",
        privacySecurity = "Gizlilik", themeStore = "Temalar", fontStore = "Yazı Tipleri",
        voiceCall = "Sesli Arama", videoCall = "Görüntülü", postReel = "Paylaş", comments = "Yorumlar",
        shareReel = "Paylaş", reelSave = "Kaydet", reelDownload = "İndir", reelSpeed = "Hız",
        reelFollow = "Takip Et", reelFollowing = "Takip", reelFeedForYou = "Senin İçin", reelFeedSaved = "Kaydedilenler",
        getStarted = "Başla", signIn = "Giriş Yap"
    )
    AppLanguage.VI -> localizedPack(
        tagline = "Chat Của Bạn, Phong Cách Của Bạn.", tabChats = "Trò chuyện", tabGroups = "Nhóm", tabReels = "Reels",
        tabCustomize = "Giao diện", tabProfile = "Hồ sơ", searchChats = "Tìm kiếm...",
        typeMessage = "Tin nhắn...", send = "Gửi", save = "Lưu", cancel = "Hủy", close = "Đóng",
        settings = "Cài đặt", language = "Ngôn ngữ", profile = "Hồ sơ", logout = "Đăng xuất",
        privacySecurity = "Quyền riêng tư", themeStore = "Chủ đề", fontStore = "Phông chữ",
        voiceCall = "Gọi thoại", videoCall = "Gọi video", postReel = "Đăng", comments = "Bình luận",
        shareReel = "Chia sẻ", reelSave = "Lưu", reelDownload = "Tải xuống", reelSpeed = "Tốc độ",
        reelFollow = "Theo dõi", reelFollowing = "Đang theo dõi", reelFeedForYou = "Dành cho bạn", reelFeedSaved = "Đã lưu"
    )
    AppLanguage.TH -> localizedPack(
        tagline = "แชทของคุณ สไตล์ของคุณ", tabChats = "แชท", tabGroups = "กลุ่ม", tabReels = "รีลส์",
        tabCustomize = "ธีม", tabProfile = "โปรไฟล์", searchChats = "ค้นหา...",
        typeMessage = "ข้อความ...", send = "ส่ง", save = "บันทึก", cancel = "ยกเลิก", close = "ปิด",
        settings = "การตั้งค่า", language = "ภาษา", profile = "โปรไฟล์", logout = "ออกจากระบบ",
        privacySecurity = "ความเป็นส่วนตัว", themeStore = "ธีม", fontStore = "ฟอนต์",
        voiceCall = "โทรเสียง", videoCall = "วิดีโอคอล", postReel = "โพสต์", comments = "ความคิดเห็น",
        shareReel = "แชร์", reelSave = "บันทึก", reelDownload = "ดาวน์โหลด", reelSpeed = "ความเร็ว",
        reelFollow = "ติดตาม", reelFollowing = "กำลังติดตาม", reelFeedForYou = "สำหรับคุณ", reelFeedSaved = "ที่บันทึก"
    )
    AppLanguage.FA, AppLanguage.PS -> localizedPack(
        tagline = "گفتگوی شما، سبک شما.", tabChats = "چت‌ها", tabGroups = "گروه‌ها", tabReels = "ریلز",
        tabCustomize = "تم", tabProfile = "پروفایل", searchChats = "جستجو...",
        typeMessage = "پیام...", send = "ارسال", save = "ذخیره", cancel = "لغو", close = "بستن",
        settings = "تنظیمات", language = "زبان", profile = "پروفایل", logout = "خروج",
        privacySecurity = "حریم خصوصی", themeStore = "فروشگاه تم", fontStore = "فونت",
        voiceCall = "تماس صوتی", videoCall = "تماس تصویری", postReel = "ارسال ریل", comments = "نظرات",
        shareReel = "اشتراک", reelSave = "ذخیره", reelDownload = "دانلود", reelSpeed = "سرعت",
        reelFollow = "دنبال کردن", reelFollowing = "دنبال شده", reelFeedForYou = "برای شما", reelFeedSaved = "ذخیره شده"
    )
    AppLanguage.SW -> localizedPack(
        tagline = "Soga Yako, Mtindo Wako.", tabChats = "Soga", tabGroups = "Vikundi", tabReels = "Reels",
        tabCustomize = "Mandhari", tabProfile = "Wasifu", searchChats = "Tafuta...",
        typeMessage = "Ujumbe...", send = "Tuma", save = "Hifadhi", cancel = "Ghairi", close = "Funga",
        settings = "Mipangilio", language = "Lugha", profile = "Wasifu", logout = "Toka",
        privacySecurity = "Faragha", themeStore = "Mandhari", fontStore = "Fonti",
        voiceCall = "Simu", videoCall = "Simu Video", postReel = "Chapisha", comments = "Maoni",
        shareReel = "Shiriki", reelSave = "Hifadhi", reelDownload = "Pakua", reelSpeed = "Kasi",
        reelFollow = "Fuata", reelFollowing = "Unafuata", reelFeedForYou = "Kwako", reelFeedSaved = "Zilizohifadhiwa"
    )
    AppLanguage.NL -> localizedPack(
        tagline = "Jouw Chat, Jouw Vibe.", tabChats = "Chats", tabGroups = "Groepen", tabReels = "Reels",
        tabCustomize = "Stijl", tabProfile = "Profiel", searchChats = "Zoeken...",
        typeMessage = "Bericht...", send = "Stuur", save = "Opslaan", cancel = "Annuleer", close = "Sluit",
        settings = "Instellingen", language = "Taal", profile = "Profiel", logout = "Uitloggen",
        privacySecurity = "Privacy", themeStore = "Thema's", fontStore = "Lettertypen",
        voiceCall = "Bellen", videoCall = "Videobellen", postReel = "Plaatsen", comments = "Reacties",
        shareReel = "Delen", reelSave = "Opslaan", reelDownload = "Downloaden", reelSpeed = "Snelheid",
        reelFollow = "Volgen", reelFollowing = "Volgend", reelFeedForYou = "Voor jou", reelFeedSaved = "Opgeslagen"
    )
    AppLanguage.PL -> localizedPack(
        tagline = "Twój Czat, Twój Styl.", tabChats = "Czaty", tabGroups = "Grupy", tabReels = "Rolki",
        tabCustomize = "Styl", tabProfile = "Profil", searchChats = "Szukaj...",
        typeMessage = "Wiadomość...", send = "Wyślij", save = "Zapisz", cancel = "Anuluj", close = "Zamknij",
        settings = "Ustawienia", language = "Język", profile = "Profil", logout = "Wyloguj",
        privacySecurity = "Prywatność", themeStore = "Motywy", fontStore = "Czcionki",
        voiceCall = "Połączenie", videoCall = "Wideo", postReel = "Opublikuj", comments = "Komentarze",
        shareReel = "Udostępnij", reelSave = "Zapisz", reelDownload = "Pobierz", reelSpeed = "Prędkość",
        reelFollow = "Obserwuj", reelFollowing = "Obserwowani", reelFeedForYou = "Dla Ciebie", reelFeedSaved = "Zapisane"
    )
    AppLanguage.UK -> localizedPack(
        tagline = "Твій Чат, Твій Вайб.", tabChats = "Чати", tabGroups = "Групи", tabReels = "Reels",
        tabCustomize = "Теми", tabProfile = "Профіль", searchChats = "Пошук...",
        typeMessage = "Повідомлення...", send = "Надіслати", save = "Зберегти", cancel = "Скасувати", close = "Закрити",
        settings = "Налаштування", language = "Мова", profile = "Профіль", logout = "Вийти",
        privacySecurity = "Приватність", themeStore = "Теми", fontStore = "Шрифти",
        voiceCall = "Дзвінок", videoCall = "Відеодзвінок", postReel = "Додати", comments = "Коментарі",
        shareReel = "Поділитися", reelSave = "Зберегти", reelDownload = "Завантажити", reelSpeed = "Швидкість",
        reelFollow = "Стежити", reelFollowing = "Підписано", reelFeedForYou = "Для вас", reelFeedSaved = "Збережені"
    )
    else -> EnglishStrings
}
