# 🚀 启动指南

## ✅ 问题已修复

我已经修复了以下问题：

### 1. 私钥验证优化
- ✅ 当私钥未配置时，应用会立即抛出明确的错误信息
- ✅ 提供友好的错误提示，指导用户如何配置

### 2. 配置已完成检查

您的配置文件已包含：
- ✅ 合约地址: `0xEA9D8EEd095cf70c12F1D45aEbd710Ca8918be28`
- ✅ 私钥已配置

---

## 🎯 立即启动

### 方式 1: 在当前终端重新启动

```bash
mvn clean spring-boot:run
```

### 方式 2: 使用 IDE

在 IDE 中右键点击 `SctBackendApplication.java`，选择"Run"。

---

## 📋 启动检查清单

启动成功后，您应该看到以下日志：

```
✅ 成功连接到节点
✅ Owner 账户加载成功: 0x...
✅ 交易管理器创建成功
✅ 事件监听器已启动

========================================
🚀 预付费教育合约后端服务已启动
📝 API 端口: 8080
🔗 区块链网络: Conflux eSpace
========================================
```

---

## 🧪 快速测试

### 1. 健康检查
```bash
curl http://localhost:8080/api/courses/health
```

### 2. 发布课程
```bash
curl -X POST http://localhost:8080/api/courses/create \
  -H "Content-Type: application/json" \
  -d "{\"courseId\": 1001, \"totalLessons\": 10, \"totalPriceCfx\": 100}"
```

或在 Windows PowerShell 中：
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/courses/create" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"courseId": 1001, "totalLessons": 10, "totalPriceCfx": 100}'
```

---

## ❌ 如果还是报错

### 错误 1: "未配置私钥"
**原因**: 私钥格式不正确或为空

**解决**:
1. 检查 `application.yml` 中的 `private-key` 字段
2. 确保私钥格式为: `0x` 开头 + 64位十六进制字符
3. 不要包含空格或换行符

### 错误 2: 编译错误
**原因**: Maven 缓存问题

**解决**:
```bash
mvn clean install -U
```

### 错误 3: 端口被占用
**原因**: 8080 端口已被其他程序占用

**解决**:
修改 `application.yml`:
```yaml
server:
  port: 8081  # 改为其他端口
```

---

## 📚 相关文档

- **SETUP.md**: 详细配置指南
- **README.md**: 项目架构和 API 文档
- **test-api.bat**: Windows 测试脚本

---

## 💡 核心修改说明

### Web3Config.java
```java
// 修改前: 返回 null，导致依赖注入失败
public Credentials credentials() {
    if (privateKey未配置) {
        return null;  // ❌ 问题
    }
}

// 修改后: 抛出明确异常
public Credentials credentials() {
    if (privateKey未配置) {
        throw new IllegalStateException("未配置私钥！"); // ✅ 清晰提示
    }
}
```

这样做的好处：
1. 启动时立即发现配置问题
2. 错误信息清晰明确
3. 不会出现"运行时空指针"错误

---

**准备好了吗？立即在终端执行：**

```bash
mvn clean spring-boot:run
```

🎉 祝您使用愉快！
