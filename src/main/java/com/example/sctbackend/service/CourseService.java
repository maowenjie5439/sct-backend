package com.example.sctbackend.service;

import com.example.sctbackend.config.Web3Config;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.tx.RawTransactionManager;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;

/**
 * 课程服务 - 负责与合约的"写"操作
 * 核心功能：发布课程到链上
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService {
    
    private final Web3j web3j;
    private final Credentials credentials;
    private final Web3Config web3Config;
    private final RawTransactionManager transactionManager;
    
    /**
     * 发布课程到链上
     * 
     * @param courseId 课程ID
     * @param totalLessons 总课时数
     * @param totalPriceCfx 课程总价 (单位: CFX)
     * @return 交易哈希
     */
    public String createCourse(Long courseId, BigInteger totalLessons, BigInteger totalPriceCfx, String merchant) {
        try {
            log.info("========================================");
            log.info("开始发布课程");
            log.info("课程ID: {}", courseId);
            log.info("总课时数: {}", totalLessons);
            log.info("课程价格: {} CFX", totalPriceCfx);
            log.info("机构地址: {}", merchant);
            log.info("========================================");
            
            // ============================================================
            // 步骤 1: 构造函数调用数据 (ABI 编码)
            // ============================================================
            String encodedFunction = encodeFunctionCall(courseId, totalLessons, totalPriceCfx, merchant);
            log.debug("函数编码: {}", encodedFunction);
            
            // ============================================================
            // 步骤 2: 获取当前账户的 Nonce (交易序号，防止重放攻击)
            // ============================================================
            BigInteger nonce = getNonce(credentials.getAddress());
            log.debug("Nonce: {}", nonce);
            
            // ============================================================
            // 步骤 3: 获取 Gas Price 和 Gas Limit
            // ============================================================
            BigInteger gasPrice = web3Config.getGasPrice();
            BigInteger gasLimit = web3Config.getGasLimit();
            log.debug("Gas 价格: {} Wei", gasPrice);
            log.debug("Gas 上限: {}", gasLimit);
            
            // ============================================================
            // 步骤 4: 构造原始交易 (RawTransaction)
            // ============================================================
            RawTransaction rawTransaction = RawTransaction.createTransaction(
                nonce,                              // 交易序号
                gasPrice,                           // Gas 价格
                gasLimit,                           // Gas 限制
                web3Config.getNormalizedContractAddress(),    // 合约地址
                BigInteger.ZERO,                    // 转账金额 (此函数不需要转账，设为 0)
                encodedFunction                     // 函数调用数据
            );
            
            log.debug("原始交易已构造");
            
            // ============================================================
            // 步骤 5: 签名并发送交易
            // ============================================================
            EthSendTransaction transactionResponse = transactionManager.signAndSend(rawTransaction);
            
            // ============================================================
            // 步骤 6: 检查交易是否成功发送
            // ============================================================
            if (transactionResponse.hasError()) {
                String errorMsg = transactionResponse.getError().getMessage();
                log.error("交易发送失败: {}", errorMsg);
                throw new RuntimeException("交易失败: " + errorMsg);
            }
            
            String transactionHash = transactionResponse.getTransactionHash();
            log.info("交易已发送");
            log.info("交易哈希: {}", transactionHash);
            log.info("浏览器: https://evmtestnet.confluxscan.io/tx/{}", transactionHash);
            log.info("========================================");
            
            return transactionHash;
            
        } catch (Exception e) {
            log.error("发布课程失败", e);
            throw new RuntimeException("发布课程失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 编码函数调用 (ABI 编码)
     * 对应合约函数: createCourse(uint256 _courseId, uint256 _totalLessons, uint256 _totalPriceCfx)
     * 
     * @param courseId 课程ID
     * @param totalLessons 总课时数
     * @param totalPriceCfx 课程价格 (CFX)
     * @return 编码后的十六进制字符串
     */
    private String encodeFunctionCall(Long courseId, BigInteger totalLessons, BigInteger totalPriceCfx, String merchant) {
        // 定义函数签名
        Function function = new Function(
            "createCourse",  // 函数名
            Arrays.asList(   // 输入参数列表
                new Uint256(BigInteger.valueOf(courseId)),   // _courseId
                new Uint256(totalLessons),                   // _totalLessons
                new Uint256(totalPriceCfx),                  // _totalPriceCfx
                new org.web3j.abi.datatypes.Address(merchant) // _merchant
            ),
            Collections.emptyList()  // 输出参数（此函数无返回值）
        );
        
        // 使用 Web3j 的 FunctionEncoder 进行 ABI 编码
        return FunctionEncoder.encode(function);
    }
    
    /**
     * 获取账户的当前 Nonce (交易计数)
     * Nonce 用于标识交易的顺序，防止重放攻击
     * 
     * @param address 账户地址
     * @return Nonce 值
     */
    private BigInteger getNonce(String address) {
        try {
            EthGetTransactionCount ethGetTransactionCount = web3j
                .ethGetTransactionCount(address, org.web3j.protocol.core.DefaultBlockParameterName.PENDING)
                .send();
            
            return ethGetTransactionCount.getTransactionCount();
        } catch (Exception e) {
            log.error("获取 Nonce 失败", e);
            throw new RuntimeException("获取 Nonce 失败: " + e.getMessage(), e);
        }
    }
}
