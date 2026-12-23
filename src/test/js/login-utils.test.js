const test = require('node:test');
const assert = require('node:assert/strict');

const utils = require('../../main/resources/static/js/login-utils.js');

test('正常输入通过校验', () => {
    const result = utils.validateLoginForm({
        username: 'tom',
        password: '123456',
        captchaCode: '0123'
    });

    assert.equal(result.valid, true);
    assert.equal(result.errors.username, '');
    assert.equal(result.errors.password, '');
    assert.equal(result.errors.captchaCode, '');
});

test('用户名为空时提示必填', () => {
    const result = utils.validateLoginForm({
        username: '   ',
        password: '123456',
        captchaCode: '0123'
    });

    assert.equal(result.valid, false);
    assert.equal(result.errors.username, '请输入用户名');
});

test('用户名超过长度上限时提示', () => {
    const result = utils.validateLoginForm({
        username: 'a'.repeat(51),
        password: '123456',
        captchaCode: '0123'
    });

    assert.equal(result.valid, false);
    assert.equal(result.errors.username, '用户名不能超过 50 个字符');
});

test('密码为空或超长时提示', () => {
    assert.equal(utils.validatePassword(''), '请输入密码');
    assert.equal(utils.validatePassword('a'.repeat(65)), '密码不能超过 64 个字符');
    assert.equal(utils.validatePassword('a'.repeat(64)), '');
});

test('验证码必须是 4 位数字', () => {
    assert.equal(utils.validateCaptcha(''), '请输入验证码');
    assert.equal(utils.validateCaptcha('123'), '验证码应为 4 位数字');
    assert.equal(utils.validateCaptcha('12a4'), '验证码应为 4 位数字');
    assert.equal(utils.validateCaptcha('12345'), '验证码应为 4 位数字');
    assert.equal(utils.validateCaptcha('0000'), '');
});

test('401 显示后端返回的用户名或密码错误', () => {
    const info = utils.getLoginError(401, '用户名或密码错误');

    assert.equal(info.type, 'credentials');
    assert.equal(info.text, '用户名或密码错误');
    assert.equal(info.lockSeconds, 0);
});

test('401 没有后端文案时使用默认提示', () => {
    const info = utils.getLoginError(401, '');

    assert.equal(info.type, 'credentials');
    assert.equal(info.text, '用户名或密码错误');
});

test('403 走账号封禁提示', () => {
    const info = utils.getLoginError(403, '');

    assert.equal(info.type, 'banned');
    assert.equal(info.text, '账号已被封禁，请联系管理员');
});

test('423 从后端提示中解析锁定分钟数', () => {
    const info = utils.getLoginError(423, '密码错误次数过多，账号已锁定，请 20 分钟后再试');

    assert.equal(info.type, 'locked');
    assert.equal(info.lockSeconds, 1200);
    assert.equal(info.text, '密码错误次数过多，账号已锁定，请 20 分钟后再试');
});

test('423 缺少分钟信息时兜底锁定 60 秒', () => {
    const info = utils.getLoginError(423, '账号已锁定');

    assert.equal(info.type, 'locked');
    assert.equal(info.lockSeconds, 60);
});

test('400 与 422 都按参数/验证码错误处理', () => {
    assert.equal(utils.getLoginError(400, '验证码已过期').type, 'invalid');
    assert.equal(utils.getLoginError(400, '验证码已过期').text, '验证码已过期');
    assert.equal(utils.getLoginError(422, '验证码错误').type, 'invalid');
    assert.equal(utils.getLoginError(422, '验证码错误').text, '验证码错误');
});

test('404 给出账号不存在提示', () => {
    assert.equal(utils.getLoginError(404, '').type, 'notFound');
    assert.equal(utils.getLoginError(404, '').text, '账号不存在，请先注册');
});

test('5xx 统一提示服务器异常，不暴露内部信息', () => {
    const info = utils.getLoginError(500, 'java.lang.NullPointerException');

    assert.equal(info.type, 'server');
    assert.equal(info.text, '服务器开小差了，请稍后重试');
});

test('倒计时格式化为 mm:ss', () => {
    assert.equal(utils.formatCountdown(1200), '20:00');
    assert.equal(utils.formatCountdown(59), '00:59');
    assert.equal(utils.formatCountdown(0), '00:00');
    assert.equal(utils.formatCountdown(-5), '00:00');
});
