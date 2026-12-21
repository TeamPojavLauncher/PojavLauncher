<h1 align="center">PojavLauncher (a.k.a. Pojav Reborn)</h1>

<a href="./README.md">Readme in English</a>

<a href="./README_RU.md">Readme на русском</a>

<img src="https://github.com/PojavLauncherTeam/PojavLauncher/blob/v3_openjdk/app_pojavlauncher/src/main/assets/pojavlauncher.png" align="left" width="130" height="150" alt="PojavLauncher logo">

[![Android CI](https://github.com/TeamPojavLauncher/PojavLauncher/workflows/Android%20CI/badge.svg)](https://github.com/TeamPojavLauncher/PojavLauncher/actions)
[![Github commit activity](https://img.shields.io/github/commit-activity/m/TeamPojavLauncher/PojavLauncher.svg?style=flat)](https://github.com/TeamPojavLauncher/PojavLauncher/graphs/commit-activity)
[![Crowdin](https://badges.crowdin.net/pojavlauncher/localized.svg)](https://crowdin.com/project/pojavlauncher)
[![Discord](https://img.shields.io/discord/1355213558631366897?color=5865F2&logo=discord&logoColor=white&label=&style=flat)](https://discord.gg/2HYpzs4gZT)
[![License: LGPL v3](https://img.shields.io/badge/License-LGPL%20v3-blue)](https://github.com/PojavLauncherTeam/PojavLauncher/blob/v3_openjdk/LICENSE)
[![Twitter Follow](https://img.shields.io/twitter/follow/PLaunchTeam.svg?style=social)](https://x.com/PLaunchTeam)

*[Boardwalk](https://github.com/zhuowei/Boardwalk)-এর ধ্বংসাবশেষ থেকে PojavLauncher-এর উদ্ভব!*

PojavLauncher হল একটি লঞ্চার যা আপনাকে আপনার Android এবং [iOS](https://github.com/PojavLauncherTeam/PojavLauncher_iOS) ডিভাইসে Minecraft: Java Edition খেলতে দেয়।

বিস্তারিত তথ্যের জন্য আমাদের [উইকি](https://pojavlauncher.app/) দেখুন!

> [!IMPORTANT]
> এটি মূল PojavLauncher নয়। এই প্রকল্পটি [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher)-এর উপর ভিত্তি করে তৈরি। আরও তথ্যের জন্য দয়া করে [DISCLAIMER.md](DISCLAIMER.md) দেখুন।

## বিষয়সূচি

* [পরিচিতি](#পরিচিতি)
* [PojavLauncher পেতে](#pojavlauncher-পেতে)
* [বিল্ড করা](#বিল্ড-করা)
    * [দ্রুত বিল্ড (সুপারিশকৃত)](#দ্রুত-বিল্ড-সুপারিশকৃত)
    * [বিস্তারিত বিল্ড](#বিস্তারিত-বিল্ড)
* [বর্তমান অবস্থা](#বর্তমান-অবস্থা)
* [পরিচিত সমস্যা](#পরিচিত-সমস্যা)
* [প্রায়শই জিজ্ঞাসিত প্রশ্ন](#প্রায়শই-জিজ্ঞাসিত-প্রশ্ন)
* [অবদান](#অবদান)
* [সহায়তা](#সহায়তা)
* [লাইসেন্স](#লাইসেন্স)
* [ক্রেডিট এবং নির্ভরতা](#ক্রেডিট--নির্ভরতা)
* [রোডম্যাপ](#রোডম্যাপ)

## পরিচিতি

* PojavLauncher হল Android এবং iOS-এর জন্য একটি Minecraft: Java Edition লঞ্চার যা [Boardwalk](https://github.com/zhuowei/Boardwalk)-এর উপর ভিত্তি করে তৈরি।
* এই লঞ্চার প্রায় সব Minecraft সংস্করণ চালাতে পারে, rd-132211 থেকে শুরু করে 26.x স্ন্যাপশট পর্যন্ত (Combat Test সংস্করণ সহ)।
* মডিংও সমর্থিত: .jar-only ইনস্টলারের মাধ্যমে Forge ও Fabric-এর মতো modloader এবং OptiFine-এর মতো মড ইনস্টল করা যায়।
* এই রেপোজিটরিতে Android-এর সোর্স কোড রয়েছে। iOS/iPadOS-এর জন্য দেখুন [PojavLauncher_iOS](https://github.com/PojavLauncherTeam/PojavLauncher_iOS)।

## PojavLauncher পেতে

PojavLauncher চারটি উপায়ে পেতে পারেন:

1. **রিলিজেস:** আমাদের [স্থিতিশীল রিলিজেস](https://github.com/TeamPojavLauncher/PojavLauncher/releases) থেকে সর্বশেষ release.apk ডাউনলোড করুন।
2. **Nightly.link:** [nightly.link](https://nightly.link/TeamPojavLauncher/PojavLauncher/workflows/android/v3_openjdk?preview) থেকে সর্বশেষ প্রি-বিল্ট অ্যাপ পান।
3. **স্বয়ংক্রিয় বিল্ডস:** [স্বয়ংক্রিয় বিল্ডস](https://github.com/TeamPojavLauncher/PojavLauncher/actions) থেকে সর্বশেষ debug.apk ডাউনলোড করুন।
4. **সোর্স থেকে বিল্ড করুন:** নীচের [বিল্ড নির্দেশিকা](#বিল্ড-করা) অনুসরণ করুন।

## বিল্ড করা

### দ্রুত বিল্ড (সুপারিশকৃত)

PojavLauncher বিল্ড করার সবচেয়ে সহজ উপায় হল আমাদের CI দ্বারা প্রদত্ত প্রি-বিল্ট JRE ব্যবহার করা।

1. রেপোজিটরি ক্লোন করুন: `git clone https://github.com/TeamPojavLauncher/PojavLauncher.git`
2. লঞ্চার বিল্ড করুন: `./gradlew :app_pojavlauncher:assembleDebug` (Windows-এ `gradlew.bat` ব্যবহার করুন)

বিল্ড করা APK `app_pojavlauncher/build/outputs/apk/debug/`-এ পাওয়া যাবে।

### বিস্তারিত বিল্ড

যদি আপনি বিল্ড প্রক্রিয়ার উপর আরও নিয়ন্ত্রণ চান, এই ধাপগুলি অনুসরণ করুন:

1. **Java Runtime Environment (JRE):** আমাদের [CI অটো বিল্ডস](https://github.com/MojoLauncher/android-openjdk-build-multiarch/actions) থেকে `jre8-pojav` আর্টিফ্যাক্ট ডাউনলোড করুন। এই প্যাকেজে সমস্ত সমর্থিত আর্কিটেকচারের প্রি-বিল্ট JRE রয়েছে। নিজেই JRE বিল্ড করতে চাইলে [android-openjdk-build-multiarch](https://github.com/MojoLauncher/android-openjdk-build-multiarch) রেপোজিটরির নির্দেশিকা অনুসরণ করুন।

2. **LWJGL:** কাস্টম LWJGL-এর বিল্ড নির্দেশিকা পাওয়া যাবে [LWJGL রেপোজিটরি](https://github.com/MojoLauncher/lwjgl3)-এ।

3. **ভাষার তালিকা:** Crowdin দ্বারা ভাষা স্বয়ংক্রিয়ভাবে যোগ হওয়ায়, বিল্ডের আগে ভাষার তালিকা জেনারেটর চালাতে হবে। প্রজেক্ট ডিরেক্টরিতে চালান:
   * Linux/macOS:
     ```bash
     chmod +x scripts/languagelist_updater.sh
     bash scripts/languagelist_updater.sh
     ```
   * Windows:
     ```batch
     scripts\languagelist_updater.bat
     ```

4. **GLFW স্টাব বিল্ড করুন:** `./gradlew :jre_lwjgl3glfw:build`

5. **লঞ্চার বিল্ড করুন:** `./gradlew :app_pojavlauncher:assembleDebug`
   * Windows-এ বিল্ড করার সময়:
     * `./gradlew` কে `.\gradlew.bat` দিয়ে প্রতিস্থাপন করুন
     * নিশ্চিত করুন যে `mojoexec`, `sdl`, `glfw` `app_pojavlauncher/src/main/jni/`-এ symlink করা আছে

## বর্তমান অবস্থা

- [x] OpenJDK 8 মোবাইল পোর্ট: ARM32, ARM64, x86, x86_64
- [x] OpenJDK 17 মোবাইল পোর্ট: ARM32, ARM64, x86, x86_64
- [x] OpenJDK 21 মোবাইল পোর্ট: ARM32, ARM64, x86, x86_64
- [x] হেডলেস মড ইনস্টলার
- [x] GUI সহ মড ইনস্টলার
- [x] OpenJDK পরিবেশে OpenGL
- [x] OpenAL (বেশিরভাগ ডিভাইসে কাজ করে)
- [x] Minecraft 1.12.2 এবং তার নিচের সংস্করণের সমর্থন
- [x] Minecraft 1.13 এবং তার উপরের সংস্করণের সমর্থন
- [x] Minecraft 1.17 (22w13a) এবং তার উপরের সংস্করণের সমর্থন
- [x] গেম সারফেস জুম করা
- [x] নেটিভ কোডে নতুন ইনপুট পাইপ পুনর্লিখিত
- [x] সম্পূর্ণ নিয়ন্ত্রণ ব্যবস্থা পুনর্লিখিত
- [x] প্রোফাইলের পরিবর্তে ইনস্ট্যান্স সিস্টেম
- [x] বাক্সের বাইরে থেকে 1.21.5 সমর্থন
- [x] mrpack/CurseForge জিপ আমদানি
- [x] LTW: কম্পিউট শেডার/ইমেজ এক্সটেনশন সক্ষম করুন
- [ ] LTW: Create এর সাথে সমস্যা সমাধান করুন
- [ ] LTW: ফ্রেমবাফারের জন্য রঙ-রেন্ডারযোগ্য ফর্ম্যাটে স্যুইচ করুন
- [ ] Mali ডিভাইসের জন্য [MobileGL](https://github.com/MobileGL-Dev/MobileGL) যোগ করুন
- [ ] মডপ্যাক/মড ম্যানেজমেন্ট টুল
- [ ] MMC-সামঞ্জস্যপূর্ণ ইনস্ট্যান্স আমদানি
- [ ] Vintage Story সমর্থন
- [ ] সাধারণ নেটিভ লাইব্রেরি মান প্রয়োগ করুন
- [ ] মড নেটিভ লাইব্রেরির জন্য Patch-on-dlopen
- [ ] আরও অনেক কিছু আসছে!

## পরিচিত সমস্যা

- কিছু ফিজিক্যাল মাউসের গতি খুব ধীর হতে পারে
- Holy GL4ES-এ বড় টেক্সচার অ্যাটলাস বিকৃত হতে পারে (মডপ্যাকে টেক্সচার প্রসারিত বা ব্লকি দেখাতে পারে)
- আরও সমস্যা থাকতে পারে, সেজন্যই আমাদের বাগ ট্র্যাকার আছে ;)

এই সমস্যাগুলোর বর্তমান অবস্থা দেখতে আমাদের [ইস্যু ট্র্যাকার](https://github.com/TeamPojavLauncher/PojavLauncher/issues) দেখুন।

## প্রায়শই জিজ্ঞাসিত প্রশ্ন

বিস্তারিত তথ্যের জন্য আমাদের [উইকি](https://pojavlauncher.app/) দেখুন।

## অবদান

অবদান স্বাগত! আমরা কেবল কোড নয়, যেকোনো ধরনের অবদানকে স্বাগত জানাই। উদাহরণস্বরূপ, আপনি [উইকি](https://pojavlauncherteam.github.io/) উন্নত করতে সাহায্য করতে পারেন, [অনুবাদে](https://crowdin.com/project/pojavlauncher) অবদান রাখতে পারেন, অথবা বাগ রিপোর্ট ও ফিচার রিকোয়েস্ট পাঠাতে পারেন।

যেকোনো কোড পরিবর্তন একটি পুল রিকোয়েস্ট হিসেবে জমা দিন। বর্ণনায় কোডের কাজ এবং এটি চালানোর ধাপ ব্যাখ্যা করতে হবে।

## সহায়তা

সহায়তার জন্য আমাদের [Discord সার্ভারে](https://discord.gg/2HYpzs4gZT) যোগ দিন।

## লাইসেন্স

PojavLauncher [GNU LGPLv3](https://github.com/PojavLauncherTeam/PojavLauncher/blob/v3_openjdk/LICENSE) লাইসেন্সের অধীনে লাইসেন্সকৃত।

## ক্রেডিট এবং নির্ভরতা

- [Boardwalk](https://github.com/zhuowei/Boardwalk) (JVM Launcher): Unknown License / [Apache License 2.0](https://github.com/zhuowei/Boardwalk/blob/master/LICENSE) অথবা [GNU GPLv2](https://github.com/zhuowei/Boardwalk/blob/master/LICENSE)
- [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher): [GNU LGPLv3 License](https://github.com/PojavLauncherTeam/PojavLauncher/blob/v3_openjdk/LICENSE)
- [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher): [GNU LGPLv3 License](https://github.com/MojoLauncher/MojoLauncher/blob/v3_openjdk/LICENSE)
- [Amethyst](https://github.com/AngelAuraMC/Amethyst-Android): [GNU LGPLv3 License](https://github.com/AngelAuraMC/Amethyst-Android/blob/v3_openjdk/LICENSE)
- Android Support Libraries: [Apache License 2.0](https://android.googlesource.com/platform/prebuilts/maven_repo/android/+/master/NOTICE.txt)
- [OpenJDK](https://github.com/PojavLauncherTeam/openjdk-multiarch-jdk8u): [GNU GPLv2 License](https://openjdk.java.net/legal/gplv2+ce.html)
- [GL4ES](https://github.com/PojavLauncherTeam/gl4es): [MIT License](https://github.com/ptitSeb/gl4es/blob/master/LICENSE)
- [Holy GL4ES](https://github.com/PojavLauncherTeam/holy-gl4es): [MIT License](https://github.com/PojavLauncherTeam/holy-gl4es/blob/main/LICENSE)
- [MobileGlues](https://github.com/MobileGL-Dev/MobileGlues): [LGPL-2.1 License](https://github.com/MobileGL-Dev/MobileGlues/blob/dev-es/LICENSE)
- [Krypton Wrapper](https://github.com/BZLZHH/NG-GL4ES): [MIT License](https://github.com/BZLZHH/NG-GL4ES/blob/main/LICENSE)
- [SimpleFPEWrapper](https://github.com/MobileGL-Dev/SimpleFPEWrapper): [GNU LGPLv3 License](https://github.com/MobileGL-Dev/SimpleFPEWrapper/blob/main/LICENSE)
- [Mesa 3D Graphics Library](https://gitlab.freedesktop.org/mesa/mesa): [MIT License](https://docs.mesa3d.org/license.html)
- [LWJGL3](https://github.com/MojoLauncher/lwjgl3): [BSD-3 License](https://github.com/LWJGL/lwjgl3/blob/master/LICENSE.md)
- [GLFW](https://github.com/MojoLauncher/glfw): [zlib license](https://github.com/MojoLauncher/glfw/blob/glfw34/LICENSE.md)
- [SDL](https://github.com/MojoLauncher/MojoSDL): [zlib license](https://github.com/MojoLauncher/MojoSDL/blob/main/LICENSE.txt)
- [LWJGL2-GLFW](https://github.com/MojoLauncher/lwjgl2-glfw): 3-Clause BSD license
- [mojoexec](https://github.com/MojoLauncher/mojoexec): [MIT License](https://github.com/MojoLauncher/mojoexec/blob/master/LICENSE)
- [pro-grade](https://github.com/pro-grade/pro-grade) (Java sandboxing security manager): [Apache License 2.0](https://github.com/pro-grade/pro-grade/blob/master/LICENSE.txt)
- [bhook](https://github.com/bytedance/bhook) (Exit code trapping): [MIT License](https://github.com/bytedance/bhook/blob/main/LICENSE)
- [Authlib-Injector](https://github.com/yushijinhun/authlib-injector) (Authorization via ely.by): [AGPL-3.0](https://github.com/yushijinhun/authlib-injector/blob/develop/LICENSE)
- [OpenAL-Soft](https://github.com/kcat/openal-soft): [GNU LIBRARY GENERAL PUBLIC LICENSE](https://github.com/kcat/openal-soft/blob/master/COPYING) এবং [modified PFFFT](https://github.com/kcat/openal-soft/blob/master/LICENSE-pffft)
- [oboe](https://github.com/google/oboe): [Apache License 2.0](https://github.com/google/oboe/blob/main/LICENSE)
- [Mineskin](https://mineskin.eu/) এবং [MCHeads](https://mc-heads.net) কে Minecraft অবতার প্রদান করার জন্য ধন্যবাদ

## রোডম্যাপ

আমরা বর্তমানে যে বিষয়গুলিতে মনোযোগ দিচ্ছি:

* নতুন রেন্ডারিং প্রযুক্তি অন্বেষণ করা।

ভবিষ্যতের পরিকল্পনায় রয়েছে:

* স্থিতিশীলতা এবং পারফরম্যান্স উন্নত করা।
* মড ইনস্টলেশনের অভিজ্ঞতা উন্নত করা।

আমরা আমাদের রোডম্যাপের জন্য সম্প্রদায়ের মতামত এবং পরামর্শকে স্বাগত জানাই। আমাদের [ইস্যু ট্র্যাকার](https://github.com/TeamPojavLauncher/PojavLauncher/issues)-এ কোনো ফিচার রিকোয়েস্ট খুলতে দ্বিধা করবেন না।
