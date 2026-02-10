# 多功能工具箱 (Kotlin/Compose)

本專案為 Android 10+ (API 29+) 的多功能工具箱示範，整合影像 OCR、圖片處理、影片裁剪、下載管理器，以及常用小工具。

## 技術選型
- Kotlin + Jetpack Compose
- MVVM + UseCase
- Hilt DI
- Room (設定/歷史/匯率快取)
- Google ML Kit 繁中 OCR
- OpenCV (去噪/銳化/對比)
- Media3 Transformer (影片裁剪)
- OkHttp + Retrofit (匯率 API + 快取)

## 專案結構
```
app/src/main/java/com/toolbox/multitool
├── data
│   ├── db
│   ├── network
│   └── repository
├── di
├── domain
│   └── usecase
├── ui
│   ├── home
│   ├── image
│   ├── settings
│   ├── utilities
│   └── video
└── util
```

## Build / Run
```bash
./gradlew assembleDebug
```

如需安裝至裝置：
```bash
./gradlew installDebug
```

## APK 打包
```bash
./gradlew assembleRelease
```

輸出路徑：
`app/build/outputs/apk/`

## 權限說明
- 相機：拍照 OCR
- 讀取媒體：選圖/選影片
- 網路：匯率 API 與直連下載
- MediaStore 寫入：輸出圖片與影片

## 注意事項
- 影片功能僅提供本機匯入裁剪與直連 URL 下載 (DownloadManager)
- 圖片/影片處理皆在本機端完成
