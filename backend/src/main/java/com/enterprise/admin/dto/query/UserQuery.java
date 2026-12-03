package com.enterprise.admin.dto.query;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 用户分页查询条件。
 */
@Data
public class UserQuery extends PageQuery {

    /** 用户名，模糊匹配 */
    private String username;

    /** 姓名，模糊匹配 */
    private String nickname;

    /** 手机号，模糊匹配 */
    private String mobile;

    /** 所属部门ID */
    private Long deptId;

    /** 是否包含下级部门 */
    private Boolean includeChildDept;

    /** 状态：1-启用，0-停用 */
    private Integer status;

    /** 创建时间起 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    /** 创建时间止 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
