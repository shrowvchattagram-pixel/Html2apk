# HTML2APK Builder — Starter Android Project

এটি HTML2APK Builder-এর প্রথম Android project scaffold।

## এই সংস্করণে যা আছে
- HTML ফাইল নির্বাচন ও import
- ZIP ফাইল extract করে `index.html` খোঁজা
- Website URL WebView-তে preview
- App name ও package name-এর input field
- APK build pipeline-এর জন্য placeholder

## গুরুত্বপূর্ণ সীমাবদ্ধতা
এই starter project এখনো APK compile করে না। `Build APK` বোতামটি স্পষ্টভাবে জানায় যে compiler pipeline এখনো যোগ করা হয়নি। প্রকৃত on-device APK generation-এর জন্য Android-compatible AAPT2/resource packaging, D8, zipalign এবং APK signing toolchain, dependency management, এবং নিরাপদ build sandbox যোগ করতে হবে।

## Build
প্রজেক্টটি AndroidIDE বা Android Studio-তে খুলে Gradle sync করে build করা যায়। Android Gradle Plugin 8.6.1, Kotlin 2.0.21, compileSdk 35 এবং minSdk 26 ব্যবহার করা হয়েছে।

## নিরাপত্তা
ZIP extraction-এ `..` path traversal entry বাদ দেওয়া হয়েছে। Production release-এর আগে ZIP bomb/size limits, HTML content security, URL allow-listing এবং signing-key protection যোগ করতে হবে।
