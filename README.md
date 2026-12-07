# SA animation — Android starter project

यह Android Studio के लिए Kotlin + Jetpack Compose starter project है।

## अभी शामिल फीचर्स
- Touch से drawing करना
- कई animation frames बनाना और चुनना
- Frame duplicate करना
- Play / Stop preview
- Brush colour और size बदलना
- Frame clear और delete करना

## APK कैसे बनाएँ
1. ZIP को extract करें।
2. Android Studio में `SA_Animation_Studio` folder खोलें।
3. Gradle sync पूरा होने दें।
4. ऊपर **Build > Build Bundle(s) / APK(s) > Build APK(s)** चुनें।
5. APK आमतौर पर `app/build/outputs/apk/debug/app-debug.apk` में बनेगा।

## GitHub से APK build
`.github/workflows/android-apk.yml` workflow जोड़ दिया गया है। Project को GitHub repository में push करने के बाद Actions tab से build चलाएँ। सफल build में APK artifact मिलेगा।

यह शुरुआती संस्करण है; MP4/GIF export, audio, layers और advanced timeline अभी शामिल नहीं हैं।


## अतिरिक्त स्टूडियो सेक्शन
- AI Cartoon tab: cartoon idea/prompt लिखने की UI।
- 3D Studio tab: 3D workflow के लिए शुरुआती screen।
- AI generation अभी सक्रिय नहीं है; इसके लिए API/service और सुरक्षित key handling चाहिए।
- वास्तविक 3D model rendering/rigging और export अभी लागू नहीं हैं।
