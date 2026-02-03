package com.example.sctbackend.controller;

import com.example.sctbackend.service.CourseServiceV2;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * 课程管理控制器
 * 提供 RESTful API 用于测试合约交互
 */
@Slf4j
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    
    private final CourseServiceV2 courseService;
    
    /**
     * 发布课程接口
     * 
     * POST /api/courses/create
     * 
     * 请求体示例:
     * {
     *   "courseId": 1001,
     *   "totalLessons": 10,
     *   "totalPriceCfx": 100,
     *   "merchant": "0xb8A47beBC055A45d9fd13331b1DDcD88c512B44A"
     * }
     * 
     * @param request 课程创建请求
     * @return 交易哈希
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createCourse(@RequestBody CreateCourseRequest request) {
        try {
            log.info("收到创建课程请求: {}", request);
            
            // 参数验证
            if (request.getCourseId() == null || request.getCourseId() <= 0) {
                return ResponseEntity.badRequest().body(createErrorResponse("课程ID必须大于0"));
            }
            
            if (request.getTotalLessons() == null || request.getTotalLessons().compareTo(BigInteger.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(createErrorResponse("课时数必须大于0"));
            }
            
            if (request.getTotalPriceCfx() == null || request.getTotalPriceCfx().compareTo(BigInteger.ZERO) <= 0) {
                return ResponseEntity.badRequest().body(createErrorResponse("价格必须大于0"));
            }

            if (request.getMerchant() == null || request.getMerchant().isBlank()) {
                return ResponseEntity.badRequest().body(createErrorResponse("机构地址不能为空"));
            }
            
            // 调用服务层发布课程
            String transactionHash = courseService.createCourse(
                request.getCourseId(),
                request.getTotalLessons(),
                request.getTotalPriceCfx(),
                request.getMerchant()
            );
            
            // 返回成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "课程发布成功");
            response.put("transactionHash", transactionHash);
            response.put("explorerUrl", "https://evmtestnet.confluxscan.io/tx/" + transactionHash);
            response.put("course", Map.of(
                "courseId", request.getCourseId(),
                "totalLessons", request.getTotalLessons(),
                "totalPriceCfx", request.getTotalPriceCfx(),
                "merchant", request.getMerchant()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("课程发布失败", e);
            return ResponseEntity.internalServerError().body(createErrorResponse(e.getMessage()));
        }
    }
    
    /**
     * 健康检查接口
     * 
     * GET /api/courses/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "SCT Backend");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
    
    /**
     * 课程创建请求 DTO
     */
    @Data
    public static class CreateCourseRequest {
        /**
         * 课程ID (必填)
         */
        private Long courseId;
        
        /**
         * 总课时数 (必填)
         */
        private BigInteger totalLessons;
        
        /**
         * 课程总价，单位: CFX (必填)
         */
        private BigInteger totalPriceCfx;

        /**
         * 机构收款地址 (必填)
         */
        private String merchant;
    }
}
