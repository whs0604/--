# 智慧旅游平台

基于 Spring Boot 2.7.18、JSP、JDBC、MySQL 5.0.67 和 Tomcat 9 的智慧旅游平台。

## 环境与启动

- JDK 11、Maven 3.6+、Tomcat 9.0.36
- MySQL 5.0.67，字符集仅使用 `utf8`
- mysql-connector-java 5.1.10

1. 启动项目自带的便携 MySQL 管理工具。
2. 在 HeidiSQL 中以 `root / x5` 连接 `localhost:3306`。
3. 执行 [travel_ai.sql](src/main/resources/travel_ai.sql)。
4. 执行 `mvn clean package`。
5. 将 `target/travel-ai.war` 或 exploded artifact 部署到 Tomcat，Application context 设置为 `/`。

演示账号：管理员 `admin / Admin@123`，普通用户 `traveler / User@123`。

## Agnes / DeepSeek

默认提供商是 Agnes。请先撤销任何曾经出现在截图或源码中的旧 Key，再在
Tomcat 启动环境中设置新的环境变量：

```text
AI_PROVIDER=agnes
AGNES_API_KEY=新生成的密钥
AI_FALLBACK_ENABLED=false
```

Agnes 默认使用 `https://apihub.agnes-ai.com/v1/chat/completions` 和
`agnes-2.0-flash`。切换 DeepSeek：

```text
AI_PROVIDER=deepseek
DEEPSEEK_API_KEY=你的DeepSeek密钥
```

也可通过 `AGNES_API_URL`、`AGNES_MODEL`、`DEEPSEEK_API_URL`、
`DEEPSEEK_MODEL` 覆盖地址和模型。Key 不应写入 Java、properties 或数据库。
Agnes 响应可能需要约一分钟，项目默认读取超时为90秒，可用
`AI_READ_TIMEOUT_MS` 调整。
默认关闭演示降级。没有密钥、余额不足、超时、限流或接口异常时，系统会记录
`failed` 并提示检查配置，不会生成本地模拟答案。如确需演示模式，可显式设置
`AI_FALLBACK_ENABLED=true`。

如果已经执行过旧版 `travel_ai.sql`，请额外执行
[upgrade_ai_provider.sql](src/main/resources/upgrade_ai_provider.sql)；升级脚本会把旧历史记录标记为
`deepseek`，新请求始终由应用写入实际提供商。新建数据库直接执行最新版完整脚本即可。

## 上传目录

默认使用系统临时目录下的 `travel-ai-uploads`，可通过 `TRAVEL_UPLOAD_DIR`
指定。仅允许不超过 5MB 的 JPG、JPEG、PNG、GIF 和 WEBP。

## 验证

运行 `mvn test` 和 `mvn package`。数据库功能需先手动执行 SQL，再通过页面验收。
