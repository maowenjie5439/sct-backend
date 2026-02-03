# Java 与智能合约交互技术手册

## 目录
1. [概述](#1-概述)
2. [技术栈](#2-技术栈)
3. [环境准备](#3-环境准备)
4. [核心概念](#4-核心概念)
5. [写操作：调用合约方法](#5-写操作调用合约方法)
6. [读操作：监听合约事件](#6-读操作监听合约事件)
7. [配置详解](#7-配置详解)
8. [常见问题](#8-常见问题)
9. [参考资料](#9-参考资料)

---

## 1. 概述

本手册介绍如何使用 **Java (Spring Boot 3)** 与 **EVM 兼容链**（如 Conflux eSpace、Ethereum）上的智能合约进行交互。

### 核心能力

| 操作类型 | 描述 | 示例场景 |
|---------|------|---------|
| **写操作 (Write)** | 后端主动调用合约方法，改变链上状态 | 发布课程、转账、授权 |
| **读操作 (Read)** | 后端被动监听链上事件 | 监听购买事件、转账通知 |

### 技术选型理由

- **Web3j**：Java 生态最成熟的以太坊客户端库
- **两种交互方式**：既提供 `RawTransaction`（便于理解底层原理），也支持 Wrapper 类（生产开发更高效）
- **轮询模式监听**：比 WebSocket 订阅更稳定，兼容性更好

---

## 2. 技术栈

| 组件 | 版本 | 说明 |
|-----|------|-----|
| Java | 17+ | LTS 版本 |
| Spring Boot | 3.2.x | 最新稳定版 |
| Web3j | 4.9.8 | 以太坊 Java 客户端 |
| Lombok | - | 简化代码 |

### Maven 依赖

```xml
<!-- Web3j 核心库 -->
<dependency>
    <groupId>org.web3j</groupId>
    <artifactId>core</artifactId>
    <version>4.9.8</version>
</dependency>
```

---

## 3. 环境准备

### 3.1 获取 RPC 节点地址

| 网络 | RPC 地址 |
|-----|---------|
| Conflux eSpace 测试网 | `https://evmtestnet.confluxrpc.com` |
| Conflux eSpace 主网 | `https://evm.confluxrpc.com` |
| Ethereum Sepolia 测试网 | `https://sepolia.infura.io/v3/YOUR_KEY` |

### 3.2 获取账户私钥

1. 打开 MetaMask
2. 点击账户 → 账户详情 → 导出私钥
3. 输入密码后复制私钥

> ⚠️ **安全警告**：
> - 测试时使用专用测试账户
> - 生产环境使用环境变量或密钥管理服务
> - 切勿将私钥提交到 Git

### 3.3 部署智能合约

部署合约后获得**合约地址**，格式：`0x` + 40位十六进制字符

---

## 4. 核心概念

### 4.1 以太坊地址

```
0xEA9D8EEd095cf70c12F1D45aEbd710Ca8918be28
│ └──────────────────────────────────────┘
│              40 个十六进制字符 (20字节)
└─ 前缀
```

### 4.2 交易 (Transaction)

发送交易需要以下参数：

| 参数 | 说明 |
|-----|------|
| `nonce` | 账户的交易计数，防止重放攻击 |
| `gasPrice` | 愿意支付的 Gas 单价 (Wei) |
| `gasLimit` | 最大 Gas 消耗量 |
| `to` | 目标地址（合约地址） |
| `value` | 转账金额 (Wei)，调用方法时通常为 0 |
| `data` | 函数调用的 ABI 编码数据 |

### 4.3 ABI 编码

将函数调用转换为十六进制数据：

```
函数签名: createCourse(uint256,uint256,uint256,address)
参数: (1001, 10, 100, 0xb8A47beBC055A45d9fd13331b1DDcD88c512B44A)

编码结果:
0xbb07c8ec                                                         ← 函数选择器 (前4字节)
00000000000000000000000000000000000000000000000000000000000003e9   ← courseId
000000000000000000000000000000000000000000000000000000000000000a   ← totalLessons
0000000000000000000000000000000000000000000000000000000000000064   ← totalPriceCfx
000000000000000000000000b8A47beBC055A45d9fd13331b1DDcD88c512B44A   ← merchant
```

### 4.4 事件 (Event)

合约通过事件通知外部世界状态变化：

```solidity
event CoursePurchased(
    address indexed student,   // indexed 参数存储在 topics
    uint256 indexed courseId,  // indexed 参数存储在 topics
    uint256 amount            // 非 indexed 参数存储在 data
);
```

**日志结构**：
- `topics[0]`: 事件签名哈希
- `topics[1]`: student 地址
- `topics[2]`: courseId
- `data`: amount

---

## 5. 写操作：调用合约方法

### 5.1 配置类

```java
@Configuration
@ConfigurationProperties(prefix = "web3")
public class Web3Config {
    
    private String rpcUrl;
    private String contractAddress;
    private String privateKey;
    
    /**
     * 创建 Web3j 实例（连接区块链节点）
     */
    @Bean
    public Web3j web3j() {
        return Web3j.build(new HttpService(rpcUrl));
    }
    
    /**
     * 加载账户凭证（用于签名交易）
     */
    @Bean
    public Credentials credentials() {
        String cleanKey = privateKey.startsWith("0x") 
            ? privateKey.substring(2) 
            : privateKey;
        return Credentials.create(cleanKey);
    }
    
    /**
     * 创建交易管理器
     */
    @Bean
    public RawTransactionManager transactionManager(Web3j web3j, Credentials credentials) {
        long chainId = web3j.ethChainId().send().getChainId().longValue();
        return new RawTransactionManager(web3j, credentials, chainId);
    }
}
```

### 5.2 发送交易完整流程（RawTransaction 方式）

```java
@Service
@RequiredArgsConstructor
public class CourseService {
    
    private final Web3j web3j;
    private final Credentials credentials;
    private final Web3Config web3Config;
    private final RawTransactionManager transactionManager;
    
    public String createCourse(Long courseId, BigInteger totalLessons, BigInteger totalPriceCfx, String merchant) {
        
        // ========== 步骤 1: ABI 编码 ==========
        Function function = new Function(
            "createCourse",  // 函数名
            Arrays.asList(
                new Uint256(BigInteger.valueOf(courseId)),
                new Uint256(totalLessons),
                new Uint256(totalPriceCfx),
                new Address(merchant)
            ),
            Collections.emptyList()  // 返回值类型（此函数无返回）
        );
        String encodedFunction = FunctionEncoder.encode(function);
        
        // ========== 步骤 2: 获取 Nonce ==========
        BigInteger nonce = web3j
            .ethGetTransactionCount(credentials.getAddress(), DefaultBlockParameterName.PENDING)
            .send()
            .getTransactionCount();
        
        // ========== 步骤 3: 设置 Gas ==========
        BigInteger gasPrice = BigInteger.valueOf(20_000_000_000L);  // 20 Gwei
        BigInteger gasLimit = BigInteger.valueOf(6_000_000L);
        
        // ========== 步骤 4: 构造原始交易 ==========
        RawTransaction rawTransaction = RawTransaction.createTransaction(
            nonce,
            gasPrice,
            gasLimit,
            web3Config.getContractAddress(),
            BigInteger.ZERO,  // value = 0（不转账）
            encodedFunction
        );
        
        // ========== 步骤 5: 签名并发送 ==========
        EthSendTransaction response = transactionManager.signAndSend(rawTransaction);
        
        // ========== 步骤 6: 检查结果 ==========
        if (response.hasError()) {
            throw new RuntimeException("交易失败: " + response.getError().getMessage());
        }
        
        return response.getTransactionHash();
    }
}
```

### 5.3 流程图

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│  ABI 编码   │ -> │  获取 Nonce │ -> │  构造交易   │ -> │  签名发送   │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
                                                                │
                                                                v
                                                         ┌─────────────┐
                                                         │  返回 TxHash │
                                                         └─────────────┘
```

### 5.4 Wrapper 方式（推荐生产）

**适用场景**：生产开发、多人协作、减少手写 ABI 代码  
**优点**：类型安全、代码简洁、可读性高

#### 5.4.1 生成 Wrapper 类

1) 将 ABI 放入 `src/main/resources/contracts/PrepaidEducation.json`  
2) 运行生成命令：

```bash
mvn web3j:generate-sources
```

**合约变更后如何重新生成：**

当合约 ABI 发生变化（如新增/修改函数参数）时，重新执行同一命令即可覆盖生成的 Java Wrapper：

```bash
mvn clean web3j:generate-sources
```

生成文件路径示例：
```
src/main/java/com/example/sctbackend/contract/PrepaidEducation.java
```

#### 5.4.2 使用 Wrapper 调用合约

```java
@Service
public class CourseServiceV2 {

    private final PrepaidEducation contract;

    public CourseServiceV2(Web3j web3j, Credentials credentials, Web3Config config) {
        this.contract = PrepaidEducation.load(
            config.getContractAddress(),
            web3j,
            credentials,
            new StaticGasProvider(config.getGasPrice(), config.getGasLimit())
        );
    }

    public String createCourse(Long courseId, BigInteger totalLessons, BigInteger totalPriceCfx, String merchant) throws Exception {
        TransactionReceipt receipt = contract.createCourse(
            BigInteger.valueOf(courseId),
            totalLessons,
            totalPriceCfx,
            merchant
        ).send();
        return receipt.getTransactionHash();
    }
}
```

> **注意**：Wrapper 方式同样使用 `credentials` 签名交易，Gas 费用由该账户支付。

---

## 6. 读操作：监听合约事件

### 6.1 监听模式对比

| 模式 | 优点 | 缺点 | 适用场景 |
|-----|------|------|---------|
| **WebSocket 订阅** | 实时性高 | 连接不稳定，需处理重连 | 前端 DApp |
| **轮询 eth_getLogs** | 稳定可靠，支持断点续传 | 有几秒延迟 | **后端服务（推荐）** |

### 6.2 轮询监听实现

```java
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "web3.event-listener", name = "enabled", havingValue = "true")
public class CourseEventListener {
    
    private final Web3j web3j;
    private final Web3Config web3Config;
    
    // 单线程定时任务
    private final ScheduledExecutorService scheduler = 
        Executors.newSingleThreadScheduledExecutor();
    
    // 记录已处理的区块
    private final AtomicReference<BigInteger> lastProcessedBlock = new AtomicReference<>();
    
    // 事件签名哈希
    private String eventSignatureHash;
    
    @PostConstruct
    public void startListening() {
        // 定义事件
        Event event = new Event("CoursePurchased", Arrays.asList(
            new TypeReference<Address>(true) {},   // student (indexed)
            new TypeReference<Uint256>(true) {},   // courseId (indexed)
            new TypeReference<Uint256>(false) {}   // amount
        ));
        eventSignatureHash = EventEncoder.encode(event);
        
        // 初始化起始区块
        BigInteger startBlock = web3j.ethBlockNumber().send().getBlockNumber();
        lastProcessedBlock.set(startBlock);
        
        // 启动轮询（每 3 秒执行一次）
        scheduler.scheduleWithFixedDelay(this::pollLogs, 0, 3000, TimeUnit.MILLISECONDS);
    }
    
    private void pollLogs() {
        try {
            // 获取最新区块
            BigInteger latestBlock = web3j.ethBlockNumber().send().getBlockNumber();
            BigInteger fromBlock = lastProcessedBlock.get().add(BigInteger.ONE);
            
            if (fromBlock.compareTo(latestBlock) > 0) {
                return;  // 没有新区块
            }
            
            // 构造过滤器
            EthFilter filter = new EthFilter(
                DefaultBlockParameter.valueOf(fromBlock),
                DefaultBlockParameter.valueOf(latestBlock),
                web3Config.getContractAddress()
            );
            filter.addSingleTopic(eventSignatureHash);
            
            // 拉取日志
            EthLog logs = web3j.ethGetLogs(filter).send();
            
            // 处理每条日志
            for (EthLog.LogResult<?> logResult : logs.getLogs()) {
                Log log = (Log) logResult.get();
                handleEvent(log);
            }
            
            // 更新进度
            lastProcessedBlock.set(latestBlock);
            
        } catch (Exception e) {
            log.error("轮询失败", e);
        }
    }
    
    private void handleEvent(Log eventLog) {
        // 解析 indexed 参数（从 topics）
        String student = "0x" + eventLog.getTopics().get(1).substring(26);
        BigInteger courseId = new BigInteger(eventLog.getTopics().get(2).substring(2), 16);
        
        // 解析非 indexed 参数（从 data）
        BigInteger amount = new BigInteger(eventLog.getData().substring(2), 16);
        
        log.info("学生 {} 购买了课程 {}, 金额 {} Wei", student, courseId, amount);
    }
    
    @PreDestroy
    public void stopListening() {
        scheduler.shutdownNow();
    }
}
```

### 6.3 事件解析示意图

```
Event Log:
┌────────────────────────────────────────────────────────────────────┐
│ topics[0]: 0x4b71ef6d...  (事件签名哈希，自动生成)                   │
│ topics[1]: 0x000...849e5fae...  (student 地址，indexed)             │
│ topics[2]: 0x000...3e9        (courseId，indexed)                  │
│ data:      0x000...64         (amount，非 indexed)                 │
└────────────────────────────────────────────────────────────────────┘
```

---

## 7. 配置详解

### application.yml

```yaml
web3:
  # RPC 节点地址
  rpc-url: https://evmtestnet.confluxrpc.com
  
  # 合约地址（必须用引号，否则 YAML 会当作十六进制数字解析）
  contract-address: "0xEA9D8EEd095cf70c12F1D45aEbd710Ca8918be28"
  
  # 私钥（必须用引号）
  private-key: "your_private_key_here"
  
  # Gas 配置
  gas:
    price: 20      # Gwei
    limit: 6000000
  
  # 事件监听配置
  event-listener:
    enabled: true
    polling-interval: 3000  # 毫秒
    from-block: latest
```

### 配置注意事项

| 配置项 | 注意事项 |
|-------|---------|
| `contract-address` | **必须用引号包裹**，否则 YAML 会把 `0x` 开头的值当作十六进制数字 |
| `private-key` | **必须用引号包裹**，生产环境用环境变量 |
| `gas.price` | 根据网络拥堵情况调整，测试网 1-20 Gwei |

---

## 8. 常见问题

### Q1: 交易发送成功但链上没有变化？

**可能原因**：
1. Gas 不足 → 提高 `gas.limit`
2. Gas 价格过低 → 提高 `gas.price`
3. 合约逻辑 `revert` → 在区块链浏览器查看交易详情

**排查方法**：
复制交易哈希到区块链浏览器查看状态

### Q2: Nonce 冲突（replacement transaction underpriced）？

**原因**：同一 Nonce 发送了多笔交易

**解决**：
1. 等待上一笔交易确认
2. 使用 `PENDING` 状态获取 Nonce
3. 实现交易队列，按顺序发送

### Q3: 事件监听没有响应？

**排查清单**：
1. `event-listener.enabled` 是否为 `true`
2. 合约地址是否正确（用引号包裹）
3. 事件签名是否与合约一致
4. 链上是否真的发生了该事件

### Q4: YAML 配置的地址被错误解析？

**症状**：日志中的地址和配置不一样

**原因**：YAML 把 `0x` 开头的值当作十六进制数字

**解决**：用引号包裹
```yaml
# ❌ 错误
contract-address: 0xEA9D8EEd...

# ✅ 正确
contract-address: "0xEA9D8EEd..."
```

---

## 9. 参考资料

- [Web3j 官方文档](https://docs.web3j.io/)
- [Conflux eSpace 文档](https://doc.confluxnetwork.org/docs/espace/)
- [以太坊 ABI 规范](https://docs.soliditylang.org/en/latest/abi-spec.html)
- [Spring Boot 3 官方文档](https://spring.io/projects/spring-boot)

---

## 附录：项目结构

```
sct-backend/
├── src/main/java/com/example/sctbackend/
│   ├── SctBackendApplication.java           # 启动类
│   ├── config/
│   │   ├── Web3Config.java                  # Web3j 配置
│   │   └── RequestLoggingFilter.java        # 请求日志
│   ├── controller/
│   │   └── CourseController.java            # REST API
│   └── service/
│       ├── CourseService.java               # 写操作
│       └── CourseEventListener.java         # 读操作（事件监听）
├── src/main/resources/
│   ├── application.yml                      # 配置文件
│   └── logback-spring.xml                   # 日志配置
└── pom.xml                                  # Maven 依赖
```

---

**文档版本**: 1.0  
**最后更新**: 2026-01-30  
**维护者**: SCT Team
