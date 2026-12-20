# 奶龙队 - CampusPilot 智能出行管家 Beta冲刺

## 一、Alpha冲刺后遗留问题与解决过程

### 问题1：历史记录功能未实现
- **问题**：Alpha阶段“历史记录”tab仅预留了前端切换逻辑，没有真正持久化和展示对话内容。
- **探索思路**：沿用项目现有的本地文件存储方式（如 `tasks.txt`），新增 `history.txt` 保存对话，避免引入数据库增加复杂度。
- **解决过程**：在 `WebApp.java` 中新增 `saveHistory` 方法，每次 `/api/chat` 成功返回后追加写入 `history.txt`；新增 `/api/history` 接口读取历史；前端 `index.html` 在切换到“历史记录”时请求 `/api/history` 并展示。期间遇到 Java 8 不支持 `Files.readString` 导致500，改用 `Files.readAllBytes` + UTF-8 解码；并统一 UTF-8 读写解决中文乱码问题。

### 问题2：大模型调用缺少重试机制
- **问题**：网络波动或接口偶发失败时，对话直接报错。
- **解决过程**：`chat` 方法增加最多3次重试，每次间隔1秒，失败时返回友好提示，并输出日志便于排查。

### 问题3：待办文件读写异常处理不足
- **问题**：`tasks.txt` 不存在或并发读写时容易异常。
- **解决过程**：`TaskTool` 增加文件不存在自动创建和异常捕获，保证待办管理稳定。

### 问题4：前端请求失败无友好提示
- **问题**：后端异常时前端无兜底文案。
- **解决过程**：`index.html` 的 fetch 增加 catch，显示“网络开小差了，请稍后再试”。

## 二、特色功能（杀手级功能）

1. **AI对话管家**：自然语言查天气、查待办、记录历史。
2. **天气查询工具**：WeatherTool 自动调用天气接口并格式化输出。
3. **待办管理工具**：TaskTool 读写 `tasks.txt`，支持待办提醒。
4. **历史记录持久化**：对话自动保存到 `history.txt`，可随时查看。
5. **紧急待办自动检测**：页面加载时自动检查今天/明天待办并重点提醒。

截图见 `beta/screenshots/`：
- `chat.png` AI对话
- `weather.png` 天气查询
- `todo.png` 待办管理
- `history.png` 历史记录
- `reminder.png` 自动检测提醒
- `test-result.png` 单元测试通过

## 三、自动化单元测试

对 `TaskTool`、`WeatherTool` 关键模块编写 JUnit 5 单元测试：
- `TaskToolTest`：验证工具类正常实例化
- `WeatherToolTest`：验证天气工具正常实例化

执行 `mvn test` 结果：`Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`，`BUILD SUCCESS`。截图见 `beta/screenshots/test-result.png`。

## 四、团队协作记录与成员心得

详见 `beta/团队协作记录.md` 与 `beta/members/` 下四份心得。

## 五、GitHub仓库

团队仓库：https://github.com/3124004103ls/Nailong-Team