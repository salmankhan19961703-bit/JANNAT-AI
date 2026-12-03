# JANNAT AI Advanced v1.2 — Android + Backend Source

## इस पैकेज में वास्तविक रूप से जोड़ा गया
- नया Android Kotlin + Jetpack Compose ऐप और JANNAT ब्रांडिंग
- चैट UI और चुने हुए AI provider के साथ backend request
- Hindi speech-to-text के लिए Android system speech recognizer intent
- Android Text-to-Speech से जवाब सुनना
- फोन में opt-in chat history (अधिकतम 200 संदेश)
- user-editable personal memory note; save/delete नियंत्रण
- OpenAI और Gemini के लिए Node.js backend adapters
- backend token check, request-size limit और health endpoint
- AI/social integrations का catalogue और setup UI

## जरूरी सेटअप
1. `backend/.env.example` की कॉपी `.env` बनाएं।
2. Server पर `APP_BEARER_TOKEN`, `OPENAI_API_KEY` और/या `GEMINI_API_KEY` सेट करें।
3. `cd backend && npm start` चलाएं (Node.js 20+)।
4. Server को HTTPS reverse proxy/domain के पीछे deploy करें।
5. Android app > Settings में HTTPS URL `/chat` और वही private bearer token सेव करें।
6. Provider selector में OPENAI या GEMINI चुनें।

## सुरक्षा
- Provider keys कभी Android APK में न डालें।
- Android app Settings में backend bearer token डालना केवल private testing के लिए है; APK/फोन से token निकाला जा सकता है। इसे production-grade user authentication का विकल्प न मानें। इसे private testing के लिए रखें; public deployment से पहले per-user auth, token rotation, rate limiting, abuse controls, HTTPS, logs redaction और secret manager जोड़ें।
- Personal memory note इस फोन में SharedPreferences में रहता है और हर AI request के साथ backend को भेजा जाता है। इसमें password, bank data, ID numbers या अन्य संवेदनशील जानकारी न लिखें।
- Chat history local opt-in है। OFF करने पर app history preference हटाता है।
- Voice input Android के system recognizer के जरिए होता है; उपलब्धता फोन/भाषा पर निर्भर है। Voice output Android TTS engine पर निर्भर है।

## Social integrations की स्थिति
Instagram, Facebook, WhatsApp Business, Telegram, YouTube, X और LinkedIn की catalogue entries मौजूद हैं, लेकिन वास्तविक OAuth/account connection इस पैकेज में implement नहीं है। प्रत्येक सेवा के developer account, OAuth consent, scopes, verification/app review और server-side token storage की जरूरत हो सकती है। केवल official APIs इस्तेमाल करें; social passwords न लें।

## Phone management की स्थिति
इस build में unrestricted phone control नहीं है। Android restrictions के भीतर user-confirmed actions अलग से जोड़े जा सकते हैं। App खोलना, notifications, contacts, calls, files और accessibility automation अलग-अलग Android permission/role flows और explicit consent मांगते हैं। किसी permission को जबरन या छिपकर enable नहीं किया जाता।

## Build
- Android Studio + JDK 17
- Package: `com.salman.jannatai`
- Min SDK 26 (Android 8.0)
- Version 1.2.0
- Run `app` debug build to create a test APK.

## अभी बाकी
- वास्तविक OAuth integrations
- Claude/Mistral/Groq backend adapters
- Cloud-synced memory and account login
- Live duplex voice conversation
- Phone action allowlist + confirmation UI
- Unit/integration tests, security review and signed release APK

यह source package है, verified production APK नहीं। Build और device testing जरूरी है।
