package com.example.sctbackend.service;

import com.example.sctbackend.config.Web3Config;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import io.reactivex.disposables.Disposable;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.EthBlockNumber;
import org.web3j.protocol.core.methods.response.EthLog;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.websocket.WebSocketService;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 课程事件监听器 - 负责监听合约的"读"操作
 * 核心功能：监听 CoursePurchased 事件（学生购买课程）
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "web3.event-listener", name = "enabled", havingValue = "true")
public class CourseEventListener {
    
    private final Web3j web3j;
    private final Web3Config web3Config;
    
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "course-event-poller");
        thread.setDaemon(true);
        return thread;
    });
    private static final int MAX_PROCESSED_LOG_CACHE_SIZE = 5000;
    private final Map<String, Boolean> processedLogCache = Collections.synchronizedMap(
        new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                return size() > MAX_PROCESSED_LOG_CACHE_SIZE;
            }
        }
    );
    private final AtomicReference<BigInteger> lastProcessedBlock = new AtomicReference<>();
    private String eventSignatureHash;
    private WebSocketService wsService;
    private Web3j wsWeb3j;
    private Disposable logSubscription;
    
    /**
     * 在服务启动时自动订阅事件
     */
    @PostConstruct
    public void startListening() {
        log.info("========================================");
        log.info("开始监听合约事件...");
        log.info("合约地址: {}", web3Config.getNormalizedContractAddress());
        log.info("========================================");
        
        try {
            // ============================================================
            // 步骤 1: 定义要监听的事件 (CoursePurchased)
            // ============================================================
            Event coursePurchasedEvent = createCoursePurchasedEvent();
            
            // ============================================================
            // 步骤 2: 计算事件签名的哈希值 (用于过滤日志)
            // ============================================================
            eventSignatureHash = EventEncoder.encode(coursePurchasedEvent);
            log.debug("事件签名哈希: {}", eventSignatureHash);
            
            // ============================================================
            // 步骤 3: 初始化起始区块
            // ============================================================
            BigInteger startBlock = resolveStartBlock();
            lastProcessedBlock.set(startBlock.subtract(BigInteger.ONE).max(BigInteger.ZERO));
            
            // ============================================================
            // 步骤 4: 启动轮询任务 (使用 eth_getLogs)
            // ============================================================
            startPollingIfEnabled();
            
            // ============================================================
            // 步骤 5: 启动订阅监听 (WebSocket)，轮询作为兜底
            // ============================================================
            startSubscriptionIfEnabled();
            
            log.info("事件监听器已启动");
            log.info("轮询间隔: {} ms", web3Config.getEventListener().getPollingInterval());
            
        } catch (Exception e) {
            log.error("启动事件监听器失败", e);
        }
    }
    
    /**
     * 在服务关闭时取消订阅
     */
    @PreDestroy
    public void stopListening() {
        scheduler.shutdownNow();
        stopSubscriptionSafely();
        log.info("事件监听器已停止");
    }
    
    /**
     * 创建 CoursePurchased 事件定义
     * 事件签名: CoursePurchased(address indexed student, uint256 indexed courseId, uint256 amount)
     */
    private Event createCoursePurchasedEvent() {
        return new Event(
            "CoursePurchased",  // 事件名称
            Arrays.asList(
                // indexed 参数会存储在 topics 中
                new TypeReference<Address>(true) {},      // student (indexed)
                new TypeReference<Uint256>(true) {},      // courseId (indexed)
                // 非 indexed 参数存储在 data 字段中
                new TypeReference<Uint256>(false) {}      // amount
            )
        );
    }
    
    /**
     * 处理 CoursePurchased 事件
     * 
     * @param eventLog 事件日志
     */
    private void handleCoursePurchasedEvent(Log eventLog) {
        try {
            log.info("========================================");
            log.info("检测到 CoursePurchased 事件");
            log.info("========================================");
            
            // ============================================================
            // 解析事件数据
            // ============================================================
            // Topics[0]: 事件签名哈希 (自动生成，无需手动解析)
            // Topics[1]: student 地址 (indexed)
            // Topics[2]: courseId (indexed)
            // Data: amount (非 indexed)
            
            // 获取 Topics
            String studentAddress = parseAddressFromTopic(eventLog.getTopics().get(1));
            BigInteger courseId = new BigInteger(eventLog.getTopics().get(2).substring(2), 16);
            
            // 获取 Data (amount)
            BigInteger amount = new BigInteger(eventLog.getData().substring(2), 16);
            
            // ============================================================
            // 输出事件信息
            // ============================================================
            log.info("学生地址: {}", studentAddress);
            log.info("课程ID: {}", courseId);
            log.info("支付金额: {} Wei ({} CFX)", amount, weiToCfx(amount));
            log.info("交易哈希: {}", eventLog.getTransactionHash());
            log.info("区块号: {}", eventLog.getBlockNumber());
            log.info("========================================");
            
            // ============================================================
            // TODO: 在这里可以添加业务逻辑
            // ============================================================
            // 例如：
            // 1. 将购买记录保存到数据库
            // 2. 发送通知给培训机构
            // 3. 更新课程销量统计
            // 4. 触发后续业务流程
            
        } catch (Exception e) {
            log.error("处理事件失败", e);
        }
    }

    /**
     * 启动轮询兜底（可独立开关）
     */
    private void startPollingIfEnabled() {
        if (!Boolean.TRUE.equals(web3Config.getEventListener().getEnablePolling())) {
            log.info("事件轮询未启用");
            return;
        }
        long pollingInterval = web3Config.getEventListener().getPollingInterval();
        scheduler.scheduleWithFixedDelay(this::pollLogsSafely, 0, pollingInterval, TimeUnit.MILLISECONDS);
        log.info("事件轮询已启动");
    }

    /**
     * 启动 WebSocket 订阅（用于低延迟实时监听）
     */
    private void startSubscriptionIfEnabled() {
        if (!Boolean.TRUE.equals(web3Config.getEventListener().getEnableSubscription())) {
            log.info("事件订阅未启用，继续使用轮询兜底");
            return;
        }
        String wsUrl = web3Config.getEventListener().getWsUrl();
        if (wsUrl == null || wsUrl.trim().isEmpty()) {
            log.warn("未配置 web3.event-listener.ws-url，订阅未启动");
            return;
        }
        try {
            wsService = new WebSocketService(wsUrl, false);
            wsService.connect();
            wsWeb3j = Web3j.build(wsService);

            EthFilter filter = new EthFilter(
                DefaultBlockParameterName.LATEST,
                DefaultBlockParameterName.LATEST,
                web3Config.getNormalizedContractAddress()
            );
            filter.addSingleTopic(eventSignatureHash);

            logSubscription = wsWeb3j.ethLogFlowable(filter).subscribe(
                this::handleSubscriptionLog,
                error -> log.error("事件订阅异常", error)
            );
            log.info("事件订阅已启动，WS: {}", wsUrl);
        } catch (Exception e) {
            log.error("启动事件订阅失败，将继续使用轮询兜底", e);
        }
    }

    /**
     * 关闭 WebSocket 订阅
     */
    private void stopSubscriptionSafely() {
        try {
            if (logSubscription != null && !logSubscription.isDisposed()) {
                logSubscription.dispose();
            }
            if (wsWeb3j != null) {
                wsWeb3j.shutdown();
            }
            if (wsService != null) {
                wsService.close();
            }
        } catch (Exception e) {
            log.warn("关闭事件订阅时出现异常", e);
        }
    }

    /**
     * 订阅回调处理（使用去重缓存，避免与轮询重复处理）
     */
    private void handleSubscriptionLog(Log log) {
        if (markLogIfNew(log)) {
            handleCoursePurchasedEvent(log);
        }
    }
    
    /**
     * 从 Topic 中解析地址
     * Topic 格式: 0x000000000000000000000000{address}
     * 
     * @param topic 事件主题
     * @return 以太坊地址
     */
    private String parseAddressFromTopic(String topic) {
        // 移除 "0x" 前缀，取后 40 位（20 字节）
        return "0x" + topic.substring(topic.length() - 40);
    }
    
    /**
     * 解析起始区块参数
     * 
     * @param fromBlock 配置中的值 (latest/earliest 或具体区块号)
     * @return DefaultBlockParameter
     */
    private org.web3j.protocol.core.DefaultBlockParameter parseFromBlock(String fromBlock) {
        if ("latest".equalsIgnoreCase(fromBlock)) {
            return DefaultBlockParameterName.LATEST;
        } else if ("earliest".equalsIgnoreCase(fromBlock)) {
            return DefaultBlockParameterName.EARLIEST;
        } else {
            try {
                return org.web3j.protocol.core.DefaultBlockParameter.valueOf(new BigInteger(fromBlock));
            } catch (NumberFormatException e) {
                log.warn("无效的起始区块: {}, 使用 LATEST", fromBlock);
                return DefaultBlockParameterName.LATEST;
            }
        }
    }
    
    /**
     * 将 Wei 转换为 CFX
     * 1 CFX = 10^18 Wei
     */
    private String weiToCfx(BigInteger wei) {
        BigInteger cfxDecimals = new BigInteger("1000000000000000000"); // 10^18
        return wei.divide(cfxDecimals).toString();
    }

    /**
     * 轮询日志，避免使用 eth_newFilter (部分节点会限制)
     */
    private void pollLogsSafely() {
        try {
            pollLogs();
        } catch (Exception e) {
            log.error("事件轮询失败", e);
        }
    }

    /**
     * 通过 eth_getLogs 拉取指定区块范围内的事件
     */
    private void pollLogs() throws Exception {
        // (获取当前链上的最新区块高度)
        EthBlockNumber blockNumber = web3j.ethBlockNumber().send();
        BigInteger latestBlock = blockNumber.getBlockNumber();
        // lastProcessedBlock 是我们上次看完的那一页（比如第 99 页）
        // 所以这次要从下一页（第 100 页）开始看
        BigInteger fromBlock = lastProcessedBlock.get().add(BigInteger.ONE);

         // 3. 检查一下：是不是还没写出新的一页？
        // 如果我们要看的页码 (100) 比最新页码 (99) 还要大，说明没有新内容
        if (fromBlock.compareTo(latestBlock) > 0) {
            return;
        }

        // 4. 构造一个“筛选器” (Filter)
        // 告诉节点：我要查从 fromBlock (100) 到 latestBlock (100) 这一页的内容
        // 且只看关于“PrepaidEducation合约”的内容
        EthFilter filter = new EthFilter(
            DefaultBlockParameter.valueOf(fromBlock),
            DefaultBlockParameter.valueOf(latestBlock),
            web3Config.getNormalizedContractAddress()
        );
        // 只看“CoursePurchased”这类特定事件
        filter.addSingleTopic(eventSignatureHash);

        // 5. 发送请求，拉取日志
        EthLog logs = web3j.ethGetLogs(filter).send();
        if (logs.getLogs() == null || logs.getLogs().isEmpty()) {
            return;
        }
        // ... 处理拉取到的日志 ...
        log.info("发现事件日志: {} 条", logs.getLogs().size());
        for (EthLog.LogResult<?> logResult : logs.getLogs()) {
            Log log = (Log) logResult.get();
            if (markLogIfNew(log)) {
                handleCoursePurchasedEvent(log);
            }
        }

        // 6. 更新进度
        // 标记我们已经看完了 latestBlock 这一页
        // 下次就从 latestBlock + 1 开始看
        lastProcessedBlock.set(latestBlock);
    }

    /**
     * 解析起始区块。latest 表示从当前最新区块开始。
     */
    private BigInteger resolveStartBlock() throws Exception {
        DefaultBlockParameter fromBlock = parseFromBlock(web3Config.getEventListener().getFromBlock());
        if (fromBlock == DefaultBlockParameterName.LATEST) {
            return web3j.ethBlockNumber().send().getBlockNumber();
        }
        if (fromBlock == DefaultBlockParameterName.EARLIEST) {
            return BigInteger.ZERO;
        }
        return ((org.web3j.protocol.core.DefaultBlockParameterNumber) fromBlock).getBlockNumber();
    }

    /**
     * 生成日志去重 key，避免订阅与轮询重复处理
     */
    private boolean markLogIfNew(Log log) {
        String key = buildLogKey(log);
        if (key == null) {
            return true;
        }
        synchronized (processedLogCache) {
            if (processedLogCache.containsKey(key)) {
                return false;
            }
            processedLogCache.put(key, Boolean.TRUE);
        }
        return true;
    }

    private String buildLogKey(Log log) {
        if (log.getTransactionHash() == null || log.getLogIndex() == null) {
            return null;
        }
        return log.getTransactionHash() + ":" + log.getLogIndex();
    }
}
