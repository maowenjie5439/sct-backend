# 🚀 快速配置指南

## 第一步：配置私钥和合约地址

### 方法 1：修改配置文件（推荐用于开发测试）

1. **打开配置文件**

找到 `src/main/resources/application.yml` 文件，修改以下两个关键配置：

```yaml
web3:
  # 1. 填入合约地址（部署后获得）
  contract-address: 0x1234567890abcdef1234567890abcdef12345678
  
  # 2. 填入 Owner 私钥（用于发布课程）
  private-key: 0xabcdef1234567890abcdef1234567890abcdef1234567890abcdef1234567890
```

### 方法 2：使用环境变量（推荐用于生产环境）

```bash
# Windows (PowerShell)
$env:WEB3_CONTRACT_ADDRESS="0x1234567890abcdef1234567890abcdef12345678"
$env:WEB3_PRIVATE_KEY="0xabcdef1234567890abcdef1234567890abcdef1234567890abcdef1234567890"

# Linux/Mac
export WEB3_CONTRACT_ADDRESS="0x1234567890abcdef1234567890abcdef12345678"
export WEB3_PRIVATE_KEY="0xabcdef1234567890abcdef1234567890abcdef1234567890abcdef1234567890"
```

然后修改 `application.yml`：

```yaml
web3:
  contract-address: ${WEB3_CONTRACT_ADDRESS:YOUR_CONTRACT_ADDRESS_HERE}
  private-key: ${WEB3_PRIVATE_KEY:YOUR_PRIVATE_KEY_HERE}
```

---

## 第二步：获取配置信息

### 📍 如何获取合约地址？

合约地址在部署智能合约后获得。

**示例部署流程**：

1. 使用 Remix IDE 或 Hardhat 部署 `PrepaidEducation.sol`
2. 部署成功后，会返回合约地址，例如：
   ```
   Contract Address: 0x1a2b3c4d5e6f7890abcdef1234567890abcdef12
   ```
3. 将此地址填入配置文件

**区块链浏览器查看**：
- 测试网: https://evmtestnet.confluxscan.io/
- 主网: https://evm.confluxscan.io/

---

### 🔑 如何获取私钥？

**使用 MetaMask**：

1. 打开 MetaMask 钱包
2. 点击账户名称旁边的三个点 ⋮
3. 选择"账户详情"
4. 点击"导出私钥"
5. 输入密码后即可查看私钥

**⚠️ 安全警告**：
- ❌ 切勿使用存有真实资产的账户
- ✅ 请创建专门用于测试的新账户
- ✅ 测试网账户可以从水龙头获取免费测试币

**Conflux eSpace 测试网水龙头**：
- https://efaucet.confluxnetwork.org/

---

## 第三步：验证配置

### 1. 检查配置文件

确认 `application.yml` 中没有以下占位符：
- ❌ `YOUR_CONTRACT_ADDRESS_HERE`
- ❌ `YOUR_PRIVATE_KEY_HERE`

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 查看启动日志

**成功启动的标志**：

```
🔗 正在连接 Conflux eSpace 节点: https://evmtestnet.confluxrpc.com
✅ 成功连接到节点，版本: Geth/v1.10.x
🔑 正在加载 Owner 账户凭证...
✅ Owner 账户加载成功: 0x1234...abcd
🔗 当前链 ID: 71
✅ 交易管理器创建成功
👂 开始监听合约事件...
✅ 事件监听器已启动

========================================
🚀 预付费教育合约后端服务已启动
📝 API 端口: 8080
🔗 区块链网络: Conflux eSpace
========================================
```

**如果看到以下错误**：

```
❌ 错误: 未配置私钥！
📝 请在 application.yml 中设置 web3.private-key
```

说明配置未生效，请重新检查配置文件。

---

## 第四步：测试功能

### 1. 健康检查

```bash
curl http://localhost:8080/api/courses/health
```

预期响应：
```json
{
  "status": "UP",
  "service": "SCT Backend",
  "timestamp": 1706612345678
}
```

### 2. 发布课程（测试写操作）

```bash
curl -X POST http://localhost:8080/api/courses/create \
  -H "Content-Type: application/json" \
  -d '{
    "courseId": 1001,
    "totalLessons": 10,
    "totalPriceCfx": 100
  }'
```

预期响应：
```json
{
  "success": true,
  "message": "课程发布成功",
  "transactionHash": "0xabcdef...",
  "explorerUrl": "https://evmtestnet.confluxscan.io/tx/0xabcdef...",
  "course": {
    "courseId": 1001,
    "totalLessons": 10,
    "totalPriceCfx": 100
  }
}
```

### 3. 触发购买事件（测试读操作）

使用 MetaMask 或前端 DApp 调用合约的 `purchaseCourse` 方法。

后端控制台会输出：
```
========================================
🔔 检测到新的课程购买事件!
========================================
👨‍🎓 学生地址: 0x1234...
📚 课程ID: 1001
💰 支付金额: 100000000000000000000 Wei (100 CFX)
========================================
```

---

## 常见问题

### Q1: 启动时提示"未配置私钥"？

**A**: 检查以下几点：
1. 配置文件路径是否正确：`src/main/resources/application.yml`
2. 私钥格式是否正确：以 `0x` 开头，共 66 位字符
3. 配置文件是否有语法错误（YAML 格式对缩进敏感）

### Q2: 如何验证私钥是否正确？

**A**: 启动日志中会显示对应的地址：
```
✅ Owner 账户加载成功: 0x1234567890abcdef...
```
对比 MetaMask 中的地址是否一致。

### Q3: 交易发送失败？

**A**: 可能的原因：
1. **Gas 不足**：确保账户有足够的 CFX
2. **Gas Price 过低**：提高 `web3.gas.price` 的值
3. **合约地址错误**：检查 `contract-address` 是否正确
4. **Nonce 冲突**：等待几秒后重试

### Q4: 事件监听器没有响应？

**A**: 检查：
1. `web3.event-listener.enabled` 是否为 `true`
2. 合约地址是否正确
3. 链上是否真实发生了 `CoursePurchased` 事件

### Q5: 如何切换到主网？

**A**: 修改 `application.yml`：
```yaml
web3:
  rpc-url: https://evm.confluxrpc.com  # 主网 RPC
```

⚠️ **警告**：主网操作需要真实的 CFX，请谨慎操作！

---

## 安全建议

### ✅ 推荐做法

1. **使用专用测试账户**：不要使用存有真实资产的账户
2. **使用环境变量**：生产环境不要在配置文件中硬编码私钥
3. **添加到 .gitignore**：
   ```
   application-local.yml
   application-prod.yml
   *.key
   *.pem
   ```
4. **使用密钥管理服务**：AWS KMS、HashiCorp Vault 等

### ❌ 禁止行为

1. ❌ 将包含真实私钥的配置文件提交到 Git
2. ❌ 在公共场合分享私钥（截图、日志等）
3. ❌ 使用存有大量资产的账户进行测试
4. ❌ 在主网进行未经测试的操作

---

## 下一步

配置完成后，您可以：

1. 📖 阅读 `README.md` 了解项目架构
2. 🧪 使用 `test-api.bat` 进行功能测试
3. 🔍 查看 `CourseService.java` 学习写操作原理
4. 👂 查看 `CourseEventListener.java` 学习事件监听原理
5. 🚀 根据业务需求扩展更多功能

---

**需要帮助？**

如果遇到问题，请检查：
1. 启动日志中的错误信息
2. 区块链浏览器中的交易状态
3. 配置文件格式是否正确

祝您使用愉快！🎉
