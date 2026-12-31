# SOHEL VAI Browser — Android Studio Source

এই ZIP-এ Android Studio-তে খোলার মতো একটি Native Android WebView browser project আছে।

## আপনার দেওয়া ৩টি কোড দেখে সংযোগ
- Worker API: `https://sohel-vai-unified-api.mk5188308.workers.dev`
- Admin login/config: `/api/admin/login`, `/api/admin/panel-config`
- UserScript bootstrap: `/v1/panel/bootstrap`
- Worker-এর allowlist অনুযায়ী Browser App কেবল `dkwin9.com`, `18bdwin24.com`, `bdwin24.one`, `www.hgzy36.com` ডোমেইনে UserScript bootstrap inject করে।
- Admin Panel-এ `UserScript / Panel Core JS Upload`-এ কোড Save করলে Worker D1-এ `panel_core_js` সংরক্ষণ করে; অ্যাপ পরের পেজ লোডে এবং ১৫ সেকেন্ড polling-এ নতুন version আনার চেষ্টা করে।
- Browser App-এর নাম/লোগো/Welcome ও বাটন কনফিগ Worker-এর `panel_config`-এ রাখা হয়। বর্তমান Worker-এ browser config fields সংরক্ষিত হয়; কিন্তু Android native toolbar-এর প্রতিটি রং/আইকন/আচরণ বদলানোর dedicated endpoint নেই। এই প্রথম সংস্করণে app-এর website/home content ও remote UserScript সংযোগ প্রস্তুত।

## Android Studio build
1. Android Studio ইনস্টল করুন (JDK 17 সহ)।
2. ZIP extract করে `SohelVaiBrowser` folder Android Studio-তে Open করুন।
3. Gradle sync শেষ হতে দিন।
4. Build > Build Bundle(s) / APK(s) > Build APK(s)।
5. APK তৈরি হবে `app/build/outputs/apk/debug/app-debug.apk` এ।

## গুরুত্বপূর্ণ
- এই ZIP-এ Admin Panel HTML, User Panel JS, বা Worker source রাখা হয়নি—আপনার নির্দেশ মতো GitHub-এ শুধু browser app source রাখার জন্য।
- আপনার Admin Panel Netlify-তে আলাদা deploy থাকবে; Worker API আলাদা Cloudflare Worker + D1-এ থাকবে।
- Browser অ্যাপের ভিতরে কোনো Worker database credential বা Admin password রাখা হয়নি।
- Browser WebView-এ cross-origin iframe-এর ভিতরের তথ্য Android/parent page থেকে পড়া যায় না; আপনার দেওয়া UserScript iframe নিজে telemetry relay করে। সব গেম সাইটের বর্তমান DOM বা policy-র সঙ্গে কাজ করবে—এমন নিশ্চয়তা দেওয়া যায় না।
- আপনার দেওয়া Worker allowlist এবং UserScript allowlist এক নয়: UserScript-এ `dkwin9.com`, `18bdwin24.com`, `bdwin24.one`, `www.hgzy36.com` আছে; Worker-এ `hgzy36.com` সহ আরও কয়েকটি host আছে। Worker POST bootstrap-এর allowlist-ই চূড়ান্ত। তাই শুধু Worker allowlist-এ থাকা exact host-গুলোতেই bootstrap সফল হবে।
- Chrome-এর সমান পূর্ণ browser নয়; এটি Chrome-like basic browser shell (tabs নয়, এক active WebView), search/navigation/back/forward/reload/download/share/home সমর্থন করে।
