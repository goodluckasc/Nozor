# Nozor 2.0 — Dahua XVR 4-channel starter

## কী আছে
- Dahua `/cam/realmonitor` RTSP URL, channel 1–4
- Main stream (`subtype=0`) ও sub stream (`subtype=1`)
- DVR add/edit/remove
- চারটি channel auto-create এবং channel name edit
- EncryptedSharedPreferences-এ DVR credential সংরক্ষণ
- Settings screen: local alert preferences, sensitivity preference, IR/Light Auto preference
- RTSP TCP, playback status overlay, Media3 error code

## GitHub-এ বসানো
1. ZIP extract করে ফাইলগুলো repository-র root-এ upload করো; folder path হুবহু রাখবে।
2. `.github/workflows/build.yml` সবার শেষে commit করো অথবা Actions থেকে workflow_dispatch চালাও।
3. Actions → Build Nozor APK → Artifacts → `Nozor-debug` থেকে APK নামাও।

## Dahua-তে Black screen হলে
1. প্রথমে একই Wi-Fi/LAN-এ ফোন থেকে DVR IP ping/reachability পরীক্ষা করো।
2. DVR-এ RTSP port সত্যিই 554 কি না যাচাই করো।
3. VLC-তে এই pattern পরীক্ষা করো:
   `rtsp://USER:PASS@DVR_IP:554/cam/realmonitor?channel=1&subtype=1`
4. DVR-এর Encode setting-এ H.264 বেছে নাও। AndroidX Media3 RTSP নথি অনুযায়ী ExoPlayer RTSP-এর জন্য H.264 sample format সমর্থন করে; H.265 stream এলে black screen হতে পারে।
5. DVR-এ channel 1–4 enabled এবং user-এর live-view permission আছে কি না যাচাই করো।
6. Remote access-এর জন্য public IP-তে RTSP port সরাসরি expose না করে VPN ব্যবহার করো। DDNS শুধু hostname; port forwarding/firewall/VPN ছাড়া বাইরে থেকে সংযোগ হবে না।

## গুরুত্বপূর্ণ সীমাবদ্ধতা
এই সংস্করণটি RTSP live view ও DVR/channel management-এর ভিত্তি। Settings screen-এর motion/human alert, sensitivity, IR Auto এবং Light Auto হলো local preference; এগুলো এখনো DVR hardware-এ command পাঠায় না। প্রকৃত control এবং push event পেতে XVR-এর exact model number, firmware version, HTTP/HTTPS port, API/ONVIF support, user privileges এবং Dahua event subscription implementation যাচাই করতে হবে। XVR 4.0 হলো firmware/UI family; এটি পূর্ণ model number নয়।

Push notification permission manifest-এ রাখা হয়েছে, কিন্তু event receiver/backend যুক্ত না হওয়া পর্যন্ত motion/human event notification আসবে না।

## নিরাপত্তা
- APK-তে DVR credential encrypted preferences-এ রাখা হয়।
- `usesCleartextTraffic=true` কেবল RTSP/HTTP compatibility-র জন্য; HTTP CGI integration যোগ করার আগে HTTPS/TLS এবং certificate policy বিবেচনা করো।
- Public internet-এ RTSP/HTTP port expose কোরো না; VPN ও firewall ব্যবহার করো।
