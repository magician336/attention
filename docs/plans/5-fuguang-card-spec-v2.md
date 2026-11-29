# 浮光 · 卡片组件规范交互版

## 目标

按照《浮光 · 卡片组件规范 v1》新增一套独立的 Kotlin / Jetpack Compose 交互版，
不改动已有一周重排原型、组件总览和桌面交付包。

## 独立范围

- Debug 交互代码与入口：`app/src/debug/java/com/attention/app/fuguang/cardspec/`（仅打入 debug 变体，不进入 release 发布包）
- 单元测试：`app/src/testDebug/java/com/attention/app/fuguang/cardspec/`
- Debug 桌面启动项新增第四个浮光入口（`浮光·卡片规范交互版`），并保留主应用与原有三个 debug 入口。

## 八拍

1. 说出事件
2. 确认要求
3. 三处冲突
4. 改完的这周
5. 一天一屏
6. 飞书又来一条
7. 三个落点
8. 整周详细

## 不可绕过的闸门

1. 确认要求未逐条完成时，界面上不存在“都对，往下算”。
2. “全都对”只把所有要求变绿，不自动跳拍。
3. 三处冲突没有全部选择时，按钮为灰色“还有 N 处没拍”。
4. 没有选择落点时，按钮为灰色“先挑一个落点”。

## 验收

- JVM 单元测试覆盖八拍顺序与全部门槛。
- `:app:assembleDebug`、`:app:testDebugUnitTest` 通过。
- 启动页第四项“浮光·卡片规范交互版（推荐）”可进入。
- 旧 APK、旧 ZIP、旧源码与旧入口保持存在。
