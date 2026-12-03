package com.enterprise.admin.common.aspect;

import com.enterprise.admin.common.annotation.OperationLog;
import com.enterprise.admin.common.util.IpUtils;
import com.enterprise.admin.entity.SysDept;
import com.enterprise.admin.entity.SysOpLog;
import com.enterprise.admin.mapper.SysDeptMapper;
import com.enterprise.admin.security.LoginUser;
import com.enterprise.admin.service.OperationLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * 操作日志切面，拦截标注 {@link OperationLog} 的方法并异步写入 sys_op_log。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    /** 敏感字段脱敏规则 */
    private static final Pattern SENSITIVE_PATTERN = Pattern.compile(
            "(?i)\"(password|oldPassword|newPassword|token)\"\\s*:\\s*\"[^\"]*\"");

    /** 请求参数最大长度 */
    private static final int MAX_PARAM_LENGTH = 4000;

    private final OperationLogService operationLogService;

    private final SysDeptMapper deptMapper;

    private final ObjectMapper objectMapper;

    /**
     * 拦截注解方法，记录成功或失败日志后继续抛出异常。
     *
     * @param joinPoint    连接点
     * @param operationLog 操作日志注解
     * @return 方法返回值
     * @throws Throwable 原方法异常
     */
    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            saveLog(joinPoint, operationLog, 1, null, start);
            return result;
        } catch (Throwable e) {
            saveLog(joinPoint, operationLog, 0, e.getMessage(), start);
            throw e;
        }
    }

    /**
     * 构建并异步保存操作日志，记录失败不影响主流程。
     *
     * @param joinPoint    连接点
     * @param operationLog 注解
     * @param status       状态：1-成功，0-失败
     * @param errorMsg     异常信息
     * @param start        开始时间戳
     */
    private void saveLog(ProceedingJoinPoint joinPoint, OperationLog operationLog,
                         Integer status, String errorMsg, long start) {
        try {
            SysOpLog opLog = new SysOpLog();
            opLog.setModule(operationLog.module());
            opLog.setOperationType(operationLog.type().getLabel());
            opLog.setStatus(status);
            opLog.setErrorMsg(truncate(errorMsg, 2000));
            opLog.setCostMs((int) (System.currentTimeMillis() - start));
            opLog.setCreateTime(LocalDateTime.now());
            opLog.setResponseSummary(status == 1 ? "success" : "fail");

            LoginUser loginUser = currentLoginUser();
            if (loginUser != null) {
                opLog.setOperatorId(loginUser.getUserId());
                opLog.setOperatorName(loginUser.getNickname());
                opLog.setDeptName(getDeptName(loginUser.getDeptId()));
            }

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                opLog.setRequestMethod(request.getMethod());
                opLog.setRequestUrl(request.getRequestURI());
                opLog.setIp(IpUtils.getClientIp(request));
                opLog.setUserAgent(truncate(request.getHeader("User-Agent"), 500));
            }
            opLog.setRequestParam(truncate(serializeArgs(joinPoint.getArgs()), MAX_PARAM_LENGTH));
            operationLogService.saveAsync(opLog);
        } catch (Exception e) {
            log.warn("操作日志记录失败：{}", e.getMessage());
        }
    }

    /**
     * 获取当前登录用户。
     *
     * @return 登录用户，未登录返回 null
     */
    private LoginUser currentLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    /**
     * 查询部门名称。
     *
     * @param deptId 部门ID
     * @return 部门名称
     */
    private String getDeptName(Long deptId) {
        if (deptId == null) {
            return null;
        }
        SysDept dept = deptMapper.selectById(deptId);
        return dept == null ? null : dept.getDeptName();
    }

    /**
     * 序列化请求参数并脱敏。
     *
     * @param args 方法参数
     * @return JSON 字符串
     */
    private String serializeArgs(Object[] args) {
        try {
            String json = objectMapper.writeValueAsString(args);
            return SENSITIVE_PATTERN.matcher(json).replaceAll("\"$1\":\"******\"");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 截断字符串，避免超长写入失败。
     *
     * @param value 原字符串
     * @param max   最大长度
     * @return 截断后的字符串
     */
    private String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
