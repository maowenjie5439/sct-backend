# 预付费教育合约后端服务 (MVP)

> 📚 **技术文档**: 请参阅 [`docs/Java与智能合约交互技术手册.md`](docs/Java与智能合约交互技术手册.md)  
> 🎯 **快速参考**: 请参阅 [`docs/快速参考卡片.md`](docs/快速参考卡片.md)

## 📝 项目简介

这是一个基于 **Spring Boot 3** 和 **Web3j** 的区块链后端服务，用于与 Conflux eSpace 上部署的 `PrepaidEducation.sol` 智能合约进行交互。

本项目专注于验证两个核心技术链路：
1. **写操作 (Write)**: 后端主动调用合约发布课程
2. **读操作 (Read)**: 后端被动监听链上的学生购买事件

---

## 🛠️ 技术栈

- **Java**: 17+
- **Spring Boot**: 3.2.1
- **Web3j**: 4.9.8
- **区块链网络**: Conflux eSpace (EVM Compatible)
- **构建工具**: Maven

---

## 📦 项目结构

```
sct-backend/
├── src/main/java/com/example/sctbackend/
│   ├── SctBackendApplication.java          # 启动类
│   ├── config/
│   │   └── Web3Config.java                 # Web3j 配置类
│   ├── controller/
│   │   └── CourseController.java           # REST API 控制器
│   └── service/
│       ├── CourseService.java              # 课程服务（写操作）
│       └── CourseEventListener.java        # 事件监听器（读操作）
├── src/main/resources/
│   └── application.yml                     # 配置文件
├── pom.xml                                 # Maven 依赖配置
└── PrepaidEducation.sol                    # 智能合约源码
```

---

## 🚀 快速开始

### 1. 配置环境

在 `src/main/resources/application.yml` 中配置以下参数：

```yaml
web3:
  # RPC 节点地址 (测试网)
  rpc-url: https://evmtestnet.confluxrpc.com
  
  # 合约地址 (部署后填入)
  contract-address: 0xYourContractAddressHere
  
  # Owner 私钥 (用于签名交易)
  # ⚠️ 警告: 生产环境请使用环境变量
  private-key: YOUR_PRIVATE_KEY_HERE
```

### 2. 安装依赖

```bash
mvn clean install
```

### 3. 启动服务

```bash
mvn spring-boot:run
```

启动成功后，您将看到：

```
========================================
🚀 预付费教育合约后端服务已启动
📝 API 端口: 8080
🔗 区块链网络: Conflux eSpace
========================================
```

---

## 📡 API 使用指南

### 1. 健康检查

**请求:**
```bash
curl http://localhost:8080/api/courses/health
```

**响应:**
```json
{
  "status": "UP",
  "service": "SCT Backend",
  "timestamp": 1706612345678
}
```

---

### 2. 发布课程 (写操作验证)

**接口:** `POST /api/courses/create`

**请求示例:**
```bash
curl -X POST http://localhost:8080/api/courses/create \
  -H "Content-Type: application/json" \
  -d '{
    "courseId": 1001,
    "totalLessons": 10,
    "totalPriceCfx": 100
  }'
```

**参数说明:**
- `courseId`: 课程ID (唯一标识)
- `totalLessons`: 总课时数
- `totalPriceCfx`: 课程总价 (单位: CFX)

**响应示例:**
```json
{
  "success": true,
  "message": "课程发布成功",
  "transactionHash": "0xabcdef1234567890...",
  "explorerUrl": "https://evmtestnet.confluxscan.io/tx/0xabcdef1234567890...",
  "course": {
    "courseId": 1001,
    "totalLessons": 10,
    "totalPriceCfx": 100
  }
}
```

---

### 3. 事件监听 (读操作验证)

事件监听器会在服务启动时自动运行。当有学生购买课程时，后端会自动捕获 `CoursePurchased` 事件并输出日志。

**触发方式:**
在区块链浏览器或前端 DApp 中，使用学生账户调用合约的 `purchaseCourse` 方法。

**日志输出示例:**
```
========================================
🔔 检测到新的课程购买事件!
========================================
👨‍🎓 学生地址: 0x1234567890abcdef...
📚 课程ID: 1001
💰 支付金额: 100000000000000000000 Wei (100 CFX)
🔗 交易哈希: 0xfedcba0987654321...
📦 区块号: 12345678
========================================
```

---

## 🔍 核心代码解析

### 模块 1: 课程发布 (CourseService.java)

核心步骤：

1. **ABI 编码**: 使用 `FunctionEncoder` 将函数调用编码为十六进制数据
2. **获取 Nonce**: 防止交易重放攻击
3. **构造原始交易**: 使用 `RawTransaction` 手动构造交易
4. **签名并发送**: 通过 `RawTransactionManager` 签名并发送到链上

**关键代码:**
```java
// ABI 编码
Function function = new Function("createCourse", 
    Arrays.asList(new Uint256(courseId), new Uint256(totalLessons), new Uint256(totalPriceCfx)),
    Collections.emptyList()
);
String encodedFunction = FunctionEncoder.encode(function);

// 构造并发送交易
RawTransaction rawTransaction = RawTransaction.createTransaction(
    nonce, gasPrice, gasLimit, contractAddress, BigInteger.ZERO, encodedFunction
);
EthSendTransaction response = transactionManager.signAndSend(rawTransaction);
```

---

### 模块 2: 事件监听 (CourseEventListener.java)

核心步骤：

1. **定义事件**: 使用 `Event` 类定义要监听的事件结构
2. **创建过滤器**: 使用 `EthFilter` 设置监听范围和条件
3. **订阅事件**: 通过 `ethLogFlowable` 实时监听区块链日志
4. **解析数据**: 从 `topics` 和 `data` 中提取事件参数

**关键代码:**
```java
// 定义事件
Event event = new Event("CoursePurchased",
    Arrays.asList(
        new TypeReference<Address>(true) {},   // student (indexed)
        new TypeReference<Uint256>(true) {},   // courseId (indexed)
        new TypeReference<Uint256>(false) {}   // amount
    )
);

// 订阅事件
web3j.ethLogFlowable(filter).subscribe(
    this::handleCoursePurchasedEvent,
    this::handleError
);
```

---

## ⚠️ 注意事项

### 安全警告

1. **私钥管理**: 
   - 开发环境可以在 `application.yml` 中配置私钥
   - 生产环境必须使用环境变量或密钥管理服务 (如 AWS KMS、HashiCorp Vault)

2. **Gas 设置**: 
   - 根据网络拥堵情况调整 Gas Price
   - 复杂交易需要提高 Gas Limit

3. **Nonce 冲突**: 
   - 并发交易可能导致 Nonce 冲突
   - 建议使用队列或锁机制

### 常见问题

**Q: 如何查看交易是否成功？**  
A: 复制控制台输出的交易哈希，在区块链浏览器中查看：
- 测试网: https://evmtestnet.confluxscan.io/
- 主网: https://evm.confluxscan.io/

**Q: 事件监听器没有响应？**  
A: 检查以下配置：
1. `web3.event-listener.enabled` 是否为 `true`
2. 合约地址是否正确
3. 事件是否真实发生在链上

**Q: 如何切换到主网？**  
A: 修改 `application.yml` 中的 `rpc-url`:
```yaml
web3:
  rpc-url: https://evm.confluxrpc.com  # 主网
```

---

## 📚 参考文档

- [Web3j 官方文档](https://docs.web3j.io/)
- [Conflux eSpace 文档](https://doc.confluxnetwork.org/docs/espace/)
- [Spring Boot 3 官方文档](https://spring.io/projects/spring-boot)

---

## 📄 License

MIT License

---

## 👨‍💻 作者

SCT Team

---

## 🎯 下一步计划

- [ ] 添加数据库持久化（存储课程和购买记录）
- [ ] 实现更多合约方法（退款、打卡等）
- [ ] 添加单元测试和集成测试
- [ ] 集成前端 DApp
- [ ] 实现交易队列管理
- [ ] 添加监控和告警机制
