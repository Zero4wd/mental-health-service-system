package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 系统日志服务
 */
public interface LogService {

    void add(Long userId, String action, String detail, String ip);

    PageResult<SystemLog> list(String keyword, int page, int size);
}
