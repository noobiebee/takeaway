/**
 * 登录页公共工具：纯函数，浏览器和 Node 单元测试共用。
 * 浏览器挂到 window.LoginUtils，Node 通过 module.exports 引入。
 */
(function (root, factory) {
    if (typeof module === 'object' && module.exports) {
        module.exports = factory();
    } else {
        root.LoginUtils = factory();
    }
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
    'use strict';

    var USERNAME_MAX = 50;
    var PASSWORD_MAX = 64;
    var CAPTCHA_LENGTH = 4;

    /**
     * 用户名只做后端能接受的宽松校验：必填、不超过数据库字段长度。
     * 不在登录页加最小长度等限制，避免拦住历史账号。
     */
    function validateUsername(value) {
        var username = String(value == null ? '' : value).trim();
        if (!username) {
            return '请输入用户名';
        }
        if (username.length > USERNAME_MAX) {
            return '用户名不能超过 ' + USERNAME_MAX + ' 个字符';
        }
        return '';
    }

    /**
     * 密码同样保持宽松：必填、不超过输入上限，长度规则由注册/改密环节负责
     */
    function validatePassword(value) {
        var password = String(value == null ? '' : value);
        if (!password) {
            return '请输入密码';
        }
        if (password.length > PASSWORD_MAX) {
            return '密码不能超过 ' + PASSWORD_MAX + ' 个字符';
        }
        return '';
    }

    /**
     * 图片验证码固定 4 位数字
     */
    function validateCaptcha(value) {
        var code = String(value == null ? '' : value).trim();
        if (!code) {
            return '请输入验证码';
        }
        if (!/^\d{4}$/.test(code)) {
            return '验证码应为 ' + CAPTCHA_LENGTH + ' 位数字';
        }
        return '';
    }

    /**
     * 一次性校验整张表单，返回逐字段错误
     */
    function validateLoginForm(values) {
        var data = values || {};
        var errors = {
            username: validateUsername(data.username),
            password: validatePassword(data.password),
            captchaCode: validateCaptcha(data.captchaCode)
        };
        return {
            valid: !Object.keys(errors).some(function (key) {
                return Boolean(errors[key]);
            }),
            errors: errors
        };
    }

    /**
     * 从后端的锁定提示里解析剩余分钟数，例如“请 20 分钟后再试”得到 1200 秒
     */
    function extractLockSeconds(message) {
        var match = /(\d+)\s*分钟/.exec(String(message == null ? '' : message));
        return match ? Number(match[1]) * 60 : 0;
    }

    /**
     * 把 HTTP 状态码和后端提示翻译成页面要展示的文案。
     * 账号不存在/密码错误后端统一返回 401，这里按后端文案展示；
     * 403 封禁、423 锁定是预留分支，后端后续启用时页面无需再改。
     */
    function getLoginError(status, message) {
        var text = String(message == null ? '' : message).trim();
        if (status === 400 || status === 422) {
            return { type: 'invalid', text: text || '请求参数有误，请检查后重试', lockSeconds: 0 };
        }
        if (status === 401) {
            return { type: 'credentials', text: text || '用户名或密码错误', lockSeconds: 0 };
        }
        if (status === 403) {
            return { type: 'banned', text: text || '账号已被封禁，请联系管理员', lockSeconds: 0 };
        }
        if (status === 404) {
            return { type: 'notFound', text: text || '账号不存在，请先注册', lockSeconds: 0 };
        }
        if (status === 423) {
            var seconds = extractLockSeconds(text);
            return {
                type: 'locked',
                text: text || '密码错误次数过多，账号已锁定，请稍后再试',
                lockSeconds: seconds || 60
            };
        }
        if (status >= 500) {
            return { type: 'server', text: '服务器开小差了，请稍后重试', lockSeconds: 0 };
        }
        return { type: 'unknown', text: text || '登录失败，请稍后重试', lockSeconds: 0 };
    }

    /**
     * 秒数格式化为 mm:ss，供锁定倒计时展示
     */
    function formatCountdown(totalSeconds) {
        var seconds = Math.max(0, Math.floor(Number(totalSeconds) || 0));
        var minutesPart = Math.floor(seconds / 60);
        var secondsPart = seconds % 60;
        return String(minutesPart).padStart(2, '0') + ':' + String(secondsPart).padStart(2, '0');
    }

    return {
        validateUsername: validateUsername,
        validatePassword: validatePassword,
        validateCaptcha: validateCaptcha,
        validateLoginForm: validateLoginForm,
        extractLockSeconds: extractLockSeconds,
        getLoginError: getLoginError,
        formatCountdown: formatCountdown
    };
});
