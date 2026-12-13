# JAJALI AI – Image to 3D Character Maker

यह Android Studio प्रोजेक्ट manual 3D workflow helper है।

## Features
- Front / Side / Back reference images चुनना और preview करना।
- पहले से बनी `.glb` / `.gltf` फाइल import करना।
- मोबाइल में 3D model rotate/zoom करके देखना।
- GLB फाइल को Android Share/Save sheet से भेजना।

## सीमाएँ
यह संस्करण फोटो से अपने-आप 3D mesh नहीं बनाता, auto-rigging/skeleton/animation नहीं बनाता और polygon/texture optimization नहीं करता। इन कामों के लिए अलग 3D reconstruction/rigging tool चाहिए। Auto Rig (17-bone humanoid skeleton + skin weights + Idle/Walk/Wave) जोड़ा गया है; इसके लिए इंटरनेट चाहिए क्योंकि three.js CDN से लोड होता है।

## Android Studio से APK
1. Android Studio में इस project folder को Open करें।
2. Gradle Sync पूरा होने दें। JDK 17 और Android SDK 35 रखें।
3. फोन में USB debugging चालू करें या Emulator चलाएँ।
4. Run दबाकर टेस्ट करें।
5. Build → Build Bundle(s) / APK(s) → Build APK(s) चुनें।
6. APK: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions
Project को GitHub repository में upload करें। Actions टैब से `Build Android APK` workflow चलाएँ। सफल होने पर `jajali-ai-debug-apk` artifact डाउनलोड करें।

## इस्तेमाल
1. Reference Images में Front, Side, Back फोटो चुनें।
2. बाहरी 3D tool में model बनाकर GLB export करें।
3. ऐप में GLB चुनें और viewer में देखें।
4. GLB Share / Save दबाएँ।

Package: `com.jajali.imageto3d` · Min Android: 6.0 (API 23) · Version 1.0.0
