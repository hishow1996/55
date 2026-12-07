# 小布构建说明（环境问题记录）

## 已知的环境问题：Gradle daemon 握手失败
本机多次出现同一故障（2026-12-07，Godot 导出也遇到同样问题）：
`NoUsableDaemonFoundException: A new daemon was started but could not be connected to`
daemon 已启动并监听 127.0.0.1，但客户端在约 10 秒内连不上。
疑似沙箱回环 TCP 受限或 CPU 限流导致握手超时。

## 已做的绕过准备
- `gradle/wrapper/` 已手工补齐：`gradle-wrapper.jar`（取自本地 Gradle 8.7 发行版）、
  `gradlew` / `gradlew.bat`（取自 Gradle 官方仓库 v8.7.0）、
  `gradle-wrapper.properties`（`distributionUrl` 指向本地 `~/downloads/gradle87.zip`，不再联网下载发行版）。
- `gradle.properties` 与 `~/.gradle/gradle.properties` 已加 `org.gradle.daemon=false`，
  构建不再经过 daemon 握手。

## 构建命令（需审批后执行）
```bash
source ~/env-android.sh
cd ~/workspace/xiaobu
./gradlew assembleDebug --no-daemon --console=plain
```
首次构建会下载 AGP/Kotlin/Compose/Room 等依赖（走代理，约数百 MB，需 10 分钟以上，
命令跑久会触发审批确认，请批准后等待完成，不要中途重跑）。
成功后 APK 在 `app/build/outputs/apk/debug/app-debug.apk`，
用 `~/Android/Sdk/build-tools/34.0.0/aapt2 dump badging` 验证包名 `com.xiaobu.app`。
