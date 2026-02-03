package com.example.sctbackend.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.RawTransactionManager;

import java.math.BigInteger;

/**
 * Web3j 配置类
 * 负责初始化 Web3j 实例、凭证加载、交易管理器等核心组件
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "web3")
public class Web3Config {
    
    /**
     * RPC 节点地址
     */
    private String rpcUrl;
    
    /**
     * 合约地址
     */
    private String contractAddress;

    /**
     * 规范化后的合约地址
     */
    private String normalizedContractAddress;
    
    /**
     * Owner 私钥
     */
    private String privateKey;
    
    /**
     * Gas 配置
     */
    private GasConfig gas;
    
    /**
     * 事件监听配置
     */
    private EventListenerConfig eventListener;
    
    /**
     * Gas 配置内部类
     */
    @Data
    public static class GasConfig {
        private Long price;  // Gas Price (Gwei)
        private Long limit;  // Gas Limit
    }
    
    /**
     * 事件监听配置内部类
     */
    @Data
    public static class EventListenerConfig {
        private Boolean enabled;
        private Boolean enablePolling;
        private Long pollingInterval;
        private String fromBlock;
        private Boolean enableSubscription;
        private String wsUrl;
    }
    
    /**
     * 创建 Web3j 实例
     * 用于与区块链节点进行通信
     */
    @Bean
    public Web3j web3j() {
        log.info("连接 Conflux eSpace RPC: {}", rpcUrl);
        Web3j web3j = Web3j.build(new HttpService(rpcUrl));
        
        // 验证连接
        try {
            String clientVersion = web3j.web3ClientVersion().send().getWeb3ClientVersion();
            log.info("连接成功，节点版本: {}", clientVersion);
        } catch (Exception e) {
            log.error("连接失败: {}", e.getMessage());
        }
        
        return web3j;
    }

    /**
     * 初始化并验证合约地址，只执行一次
     */
    @PostConstruct
    public void initContractAddress() {
        normalizedContractAddress = normalizeAddress(contractAddress);
        log.info("合约地址校验通过: {}", normalizedContractAddress);
    }
    
    /**
     * 加载 Owner 账户凭证
     * 用于签署交易
     * 
     * 注意：使用 @Bean 且不设置 required，允许返回 null
     */
    @Bean
    public Credentials credentials() {
        log.info("加载 Owner 账户凭证...");
        
        if (privateKey == null || privateKey.trim().isEmpty() || privateKey.equals("YOUR_PRIVATE_KEY_HERE")) {
            log.error("未配置私钥");
            log.error("请在 application.yml 中设置 web3.private-key");
            log.error("写操作需要私钥");
            // 抛出异常，让应用无法启动，提示用户必须配置私钥
            throw new IllegalStateException("未配置私钥，请在 application.yml 中设置 web3.private-key");
        }
        
        try {
            // 移除 "0x" 前缀（如果存在）
            String cleanPrivateKey = privateKey.startsWith("0x") ? privateKey.substring(2) : privateKey;
            
            Credentials credentials = Credentials.create(cleanPrivateKey);
            log.info("Owner 地址: {}", credentials.getAddress());
            
            return credentials;
        } catch (Exception e) {
            log.error("私钥格式错误: {}", e.getMessage());
            throw new IllegalStateException("私钥格式错误: " + e.getMessage(), e);
        }
    }
    
    /**
     * 创建交易管理器
     * 用于管理交易的 Nonce、签名、发送等操作
     */
    @Bean
    public RawTransactionManager transactionManager(Web3j web3j, Credentials credentials) {
        // 获取 ChainId (Conflux eSpace 测试网: 71, 主网: 1030)
        long chainId = getChainId(web3j);
        log.info("Chain ID: {}", chainId);
        
        // 使用 RawTransactionManager 进行手动 Nonce 管理
        RawTransactionManager txManager = new RawTransactionManager(
            web3j, 
            credentials,
            chainId
        );
        
        log.info("交易管理器已就绪");
        return txManager;
    }
    
    /**
     * 获取当前链的 Chain ID
     */
    private long getChainId(Web3j web3j) {
        try {
            BigInteger chainId = web3j.ethChainId().send().getChainId();
            return chainId.longValue();
        } catch (Exception e) {
            log.warn("获取 Chain ID 失败，使用默认值 71 (Conflux eSpace 测试网)");
            return 71L; // Conflux eSpace 测试网默认值
        }
    }
    
    /**
     * 获取 Gas Price (单位: Wei)
     */
    public BigInteger getGasPrice() {
        // 将 Gwei 转换为 Wei (1 Gwei = 10^9 Wei)
        return BigInteger.valueOf(gas.getPrice()).multiply(BigInteger.valueOf(1_000_000_000));
    }
    
    /**
     * 获取 Gas Limit
     */
    public BigInteger getGasLimit() {
        return BigInteger.valueOf(gas.getLimit());
    }

    /**
     * 获取规范化的合约地址（确保带 0x 前缀，去掉空白）
     */
    public String getNormalizedContractAddress() {
        return normalizedContractAddress;
    }

    /**
     * 规范化地址（必要时补 0x 前缀）
     */
    private String normalizeAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalStateException("Contract address is empty");
        }

        String trimmed = address.trim();
        String hex = trimmed.startsWith("0x") || trimmed.startsWith("0X")
            ? trimmed.substring(2)
            : trimmed;

        if (!hex.matches("(?i)[0-9a-f]{40}")) {
            String cleaned = hex.replaceAll("(?i)[0-9a-f]", "");
            throw new IllegalStateException(
                "合约地址必须为 40 位十六进制字符，非法字符: [" + cleaned + "], 长度: " + hex.length()
            );
        }

        return "0x" + hex.toLowerCase();
    }
}
