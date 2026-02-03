// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/security/ReentrancyGuard.sol";

/**
 * @title PrepaidEducation
 * @dev 预付费教育培训资金存管合约 (CFX 原生代币版)
 * 场景：培训机构、教培行业
 * 机制：用户购买课时包，资金冻结在合约中。每上一节课，通过“打卡”机制释放一节课的资金给机构。
 *      支持用户随时申请退还剩余未上课时的资金。
 */
contract PrepaidEducation is Ownable, ReentrancyGuard {
    uint256 public constant CFX_DECIMALS = 1e18;

    struct Course {
        uint256 id;
        uint256 price;           // 课程总价 (单位: drip)
        uint256 totalLessons;    // 总课时数
        uint256 pricePerLesson;  // 单节课价格
        address merchant;        // 课程所属机构收款地址
        bool isActive;
    }

    struct StudentCourse {
        uint256 courseId;
        uint256 lessonsTaken;    // 已上课时
        uint256 amountPaid;      // 已付总金额
        uint256 amountReleased;  // 已释放给机构的金额
        bool isActive;
        uint256 startTime;
    }

    address public regulator;    // 监管方地址 (可选)

    mapping(uint256 => Course) public courses;
    mapping(address => mapping(uint256 => StudentCourse)) public studentCourses;

    event CoursePurchased(address indexed student, uint256 indexed courseId, uint256 amount);
    event LessonCompleted(address indexed student, uint256 indexed courseId, uint256 lessonNumber);
    event RefundIssued(address indexed student, uint256 indexed courseId, uint256 amount);
    event FundsReleased(address indexed merchant, uint256 amount);
    event CourseCreated(uint256 indexed courseId, address indexed merchant, uint256 totalPrice);
    event CourseStatusUpdated(uint256 indexed courseId, bool isActive);

    constructor(address _regulator) Ownable() {
        regulator = _regulator;
    }

    // 读取课程价格 (单位: CFX)
    function getCoursePriceCfx(uint256 _courseId) external view returns (uint256) {
        Course memory course = courses[_courseId];
        require(course.id != 0, "Course not found");
        return course.price / CFX_DECIMALS;
    }

    // 1. 机构发布课程
    // 注意：_totalPriceCfx 使用 CFX 单位（如 10 表示 10 CFX）
    function createCourse(
        uint256 _courseId,
        uint256 _totalLessons,
        uint256 _totalPriceCfx,
        address _merchant
    ) external onlyOwner {
        require(courses[_courseId].id == 0, "Course already exists");
        require(_totalLessons > 0, "Lessons must be > 0");
        require(_totalPriceCfx > 0, "Price must be > 0");
        require(_merchant != address(0), "Merchant is required");
        uint256 totalPrice = _totalPriceCfx * CFX_DECIMALS;
        require(totalPrice / CFX_DECIMALS == _totalPriceCfx, "Price overflow");
        uint256 pricePerLesson = totalPrice / _totalLessons;
        courses[_courseId] = Course({
            id: _courseId,
            price: totalPrice,
            totalLessons: _totalLessons,
            pricePerLesson: pricePerLesson,
            merchant: _merchant,
            isActive: true
        });
        emit CourseCreated(_courseId, _merchant, totalPrice);
    }

    // 2. 学生购买课程 (支持直接发送 CFX)
    function purchaseCourse(uint256 _courseId) external payable nonReentrant {
        Course memory course = courses[_courseId];
        require(course.isActive, "Course not active");
        require(!studentCourses[msg.sender][_courseId].isActive, "Already enrolled");
        require(msg.value == course.price, "Incorrect CFX amount sent");

        studentCourses[msg.sender][_courseId] = StudentCourse({
            courseId: _courseId,
            lessonsTaken: 0,
            amountPaid: msg.value,
            amountReleased: 0,
            isActive: true,
            startTime: block.timestamp
        });

        emit CoursePurchased(msg.sender, _courseId, msg.value);
    }

    // 3. 上课打卡 (资金释放)
    // 实际场景中，这里通常需要 学生签名 + 机构签名 (EIP-712) 验证，
    // 或者由预言机(Oracle)接入打卡机数据来触发。
    // 为简化演示，此处仅模拟核心逻辑：增加已上课时，释放资金。
    function checkInLesson(address _student, uint256 _courseId) external onlyOwner nonReentrant {
        StudentCourse storage sc = studentCourses[_student][_courseId];
        Course memory course = courses[_courseId];

        require(sc.isActive, "Not enrolled or cancelled");
        require(sc.lessonsTaken < course.totalLessons, "All lessons completed");

        sc.lessonsTaken += 1;
        uint256 releaseAmount = course.pricePerLesson;
        
        // 如果是最后一节课，释放剩余所有资金(处理除法余数)
        if (sc.lessonsTaken == course.totalLessons) {
            releaseAmount = sc.amountPaid - sc.amountReleased;
            sc.isActive = false; // 课程结束
        }

        sc.amountReleased += releaseAmount;
        
        // 转账给机构
        (bool success, ) = course.merchant.call{value: releaseAmount}("");
        require(success, "Transfer to merchant failed");

        emit LessonCompleted(_student, _courseId, sc.lessonsTaken);
        emit FundsReleased(course.merchant, releaseAmount);
    }

    // 4. 学生申请退款 (退还剩余资金)
    function refund(uint256 _courseId) external nonReentrant {
        StudentCourse storage sc = studentCourses[msg.sender][_courseId];
        require(sc.isActive, "Not active");

        uint256 remainingAmount = sc.amountPaid - sc.amountReleased;
        require(remainingAmount > 0, "No refundable amount");

        sc.isActive = false; // 终止课程
        sc.amountReleased = sc.amountPaid; // 标记为已全额处理(释放+退款)

        // 退还剩余资金给学生
        (bool success, ) = msg.sender.call{value: remainingAmount}("");
        require(success, "Refund failed");

        emit RefundIssued(msg.sender, _courseId, remainingAmount);
    }

    // 5. 单课程上下架
    function setCourseActive(uint256 _courseId, bool _active) external onlyOwner {
        Course storage course = courses[_courseId];
        require(course.id != 0, "Course not found");
        course.isActive = _active;
        emit CourseStatusUpdated(_courseId, _active);
    }
}
