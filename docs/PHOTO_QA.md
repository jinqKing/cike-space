# 照片导入与解析测试

应用的「个人记忆」面板使用系统文件选择器。导入实况照片时，同时选择静态图和 `.MOV` 文件。程序通过 Apple 内容标识匹配两份媒体，并在应用的私有目录保存原始字节和元数据。缺少 GPS 的照片照常保存，带 GPS 的照片由 Mock 校园接口匹配燕园的近似范围。

本机原件测试样本放在仓库内的 `qa-photo/samples`（该目录被 Git 忽略）。将 `qa-photo/manifests/sample-manifest.template.json` 复制为 `qa-photo/samples/sample-manifest.json` 后，在本机填写测试文件信息。Manifest 和照片都不得提交；它们可能包含设备信息或 EXIF 元数据。该目录仅在显式指定 `photoSamplesDir` 时进入 instrumentation APK。

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest "-PphotoSamplesDir=qa-photo/samples"
```

在已选定的 Android 35+ 测试目标上，安装核验后的 debug 应用和 instrumentation APK，然后运行下面两条命令。把 `emulator-5554` 替换为选定的测试设备 ID。

```powershell
adb -s emulator-5554 shell am instrument -w -e package com.cike.space.memory com.cike.space.test/com.cike.space.memory.PhotoTestRunner
adb -s emulator-5554 shell run-as com.cike.space cat no_backup/photo-parser-report.json
```

原件测试先验证文件大小和哈希，再用应用的 `ExifMetadataReader` 解析。字段覆盖率以格式为单位，分母是该格式清单里的样本数，分子是有效读取到该字段的样本数。报告中的 `anomalies` 记录解析警告和失败，定位结果只记录字段是否存在。JPEG、DNG 和实况配对的回归用例在测试中生成，便于复现缺失 GPS、坏时间、伪装 TIFF 和名称相同但标识不同的配对失败。
