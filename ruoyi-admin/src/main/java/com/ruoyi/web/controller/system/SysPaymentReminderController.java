package com.ruoyi.web.controller.system;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * 管理后台款项提醒Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/payment-reminder")
public class SysPaymentReminderController extends BaseController
{
    @Value("${ghz.payment-reminder.enabled:false}")
    private boolean enabled;

    @Value("${ghz.payment-reminder.content:}")
    private String content;

    /**
     * 获取款项提醒配置（登录后可访问）
     */
    @GetMapping
    public AjaxResult getReminder()
    {
        Map<String, Object> data = new HashMap<>();
        data.put("enabled", enabled);
        data.put("content", content);
        return success(data);
    }
}
