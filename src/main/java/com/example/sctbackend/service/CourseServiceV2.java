package com.example.sctbackend.service;

import com.example.sctbackend.config.Web3Config;
import com.example.sctbackend.contract.PrepaidEducation;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.gas.StaticGasProvider;
import org.web3j.tuples.generated.Tuple6;

import java.math.BigInteger;

/**
 * 课程服务 V2 - 使用 Wrapper 类简化代码
 * 
 * 对比 CourseService（手动编码），这个版本更简洁、类型更安全
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceV2 {
    
    private final Web3j web3j;
    private final Credentials credentials;
    private final Web3Config web3Config;
    
    private PrepaidEducation contract;
    
    @PostConstruct
    public void init() {
        // 加载合约实例
        contract = PrepaidEducation.load(
            web3Config.getNormalizedContractAddress(),
            web3j,
            credentials,
            new StaticGasProvider(
                web3Config.getGasPrice(),
                web3Config.getGasLimit()
            )
        );
        log.info("PrepaidEducation 合约已加载: {}", web3Config.getNormalizedContractAddress());
    }
    
    // ============================================================
    // 对比：手动编码 vs Wrapper 类
    // ============================================================
    
    /**
     * 【Wrapper 方式】发布课程 - 只需一行！
     * 
     * 对比 CourseService.createCourse()：
     * - 不需要手动定义 Function
     * - 不需要手动编码 ABI
     * - 不需要手动获取 Nonce
     * - 不需要手动构造 RawTransaction
     * - 不需要手动签名发送
     * 
     * @param courseId 课程ID
     * @param totalLessons 总课时数
     * @param totalPriceCfx 课程价格（CFX）
     * @return 交易哈希
     */
    public String createCourse(Long courseId, BigInteger totalLessons, BigInteger totalPriceCfx, String merchant) {
        try {
            log.info("========================================");
            log.info("【Wrapper V2】发布课程");
            log.info("课程ID: {}", courseId);
            log.info("总课时: {}", totalLessons);
            log.info("价格: {} CFX", totalPriceCfx);
            log.info("机构地址: {}", merchant);
            log.info("========================================");
            
            // ⭐ 核心代码：只需一行！
            TransactionReceipt receipt = contract.createCourse(
                BigInteger.valueOf(courseId),
                totalLessons,
                totalPriceCfx,
                merchant
            ).send();
            
            String txHash = receipt.getTransactionHash();
            log.info("交易成功: {}", txHash);
            log.info("Gas 消耗: {}", receipt.getGasUsed());
            
            return txHash;
            
        } catch (Exception e) {
            log.error("发布课程失败", e);
            throw new RuntimeException("发布课程失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 【Wrapper 方式】查询课程价格
     */
    public BigInteger getCoursePriceCfx(Long courseId) {
        try {
            // 一行搞定！
            return contract.getCoursePriceCfx(BigInteger.valueOf(courseId)).send();
        } catch (Exception e) {
            log.error("查询课程价格失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 【Wrapper 方式】查询 Owner 地址
     */
    public String getOwner() {
        try {
            return contract.owner().send();
        } catch (Exception e) {
            log.error("查询 Owner 失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 【Wrapper 方式】查询课程所属机构地址
     */
    public String getCourseMerchant(Long courseId) {
        try {
            Tuple6<BigInteger, BigInteger, BigInteger, BigInteger, String, Boolean> course =
                contract.courses(BigInteger.valueOf(courseId)).send();
            return course.getValue5(); // merchant
        } catch (Exception e) {
            log.error("查询课程机构失败", e);
            throw new RuntimeException("查询失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 【Wrapper 方式】上课打卡
     */
    public String checkInLesson(String studentAddress, Long courseId) {
        try {
            TransactionReceipt receipt = contract.checkInLesson(
                studentAddress,
                BigInteger.valueOf(courseId)
            ).send();
            return receipt.getTransactionHash();
        } catch (Exception e) {
            log.error("打卡失败", e);
            throw new RuntimeException("打卡失败: " + e.getMessage(), e);
        }
    }
}
