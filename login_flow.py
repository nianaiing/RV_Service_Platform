# -*- coding: utf-8 -*-
"""管理员登录登出流程 pytest 测试用例"""
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

BASE_URL = "http://localhost:8080"


def test_admin_login_logout(driver):
    """打开首页 -> 登录 -> 验证主页 -> 登出"""
    # 1. 打开首页
    driver.get(BASE_URL)

    # 2. 输入账号
    username_input = WebDriverWait(driver, 10).until(
        EC.presence_of_element_located((By.XPATH, "//input[@placeholder='请输入账号']"))
    )
    username_input.clear()
    username_input.send_keys("admin")

    # 3. 输入密码
    password_input = driver.find_element(By.XPATH, "//input[@placeholder='请输入密码']")
    password_input.clear()
    password_input.send_keys("admin123")

    # 4. 选择管理员角色
    driver.find_element(
        By.XPATH, "//label[@role='radio']//span[contains(text(),'管理员')]"
    ).click()

    # 5. 点击登录按钮
    WebDriverWait(driver, 10).until(
        EC.element_to_be_clickable((By.XPATH, "//button[contains(@class,'el-button--primary')]"))
    ).click()

    # 6. 断言登录成功: 跳转至 /admin
    WebDriverWait(driver, 10).until(EC.url_contains("/admin"))
    assert "/admin" in driver.current_url, f"登录失败, 当前URL: {driver.current_url}"

    # 7. 点击登出按钮 (Element UI 按钮文本在 span 中)
    WebDriverWait(driver, 10).until(
        EC.element_to_be_clickable((By.XPATH, "//button[.//span[text()='登出账户']]"))
    ).click()

    # 8. 断言登出成功: 跳回 /login
    WebDriverWait(driver, 10).until(EC.url_contains("/login"))
    assert "/login" in driver.current_url, f"登出失败, 当前URL: {driver.current_url}"