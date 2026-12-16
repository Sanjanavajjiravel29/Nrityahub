'use strict';
const { BasePage, By } = require('./BasePage');

class LoginPage extends BasePage {
  get identifierInput() {
    return By.css('input[autocomplete="username"]');
  }

  get passwordInput() {
    return By.css('input[autocomplete="current-password"]');
  }

  get submitButton() {
    return By.css('button[type="submit"]');
  }

  get passwordToggleButton() {
    return By.css('button[aria-label="Show password"], button[aria-label="Hide password"]');
  }

  get errorBanner() {
    return By.css('div[role="alert"]');
  }

  get registerInfoButton() {
    return By.xpath("//button[contains(., 'New to the academy') or contains(., 'Request') or contains(., 'Register') or contains(., 'Account')]");
  }

  get forgotPasswordButton() {
    return By.xpath("//button[contains(., 'Forgot') or contains(., 'Reset')]");
  }

  async openLogin() {
    await this.open('/login');
    await this.driver.sleep(150);
    await this.waitFor(this.identifierInput);
  }

  async login(identifier, password) {
    await this.openLogin();
    if (identifier !== null && identifier !== undefined) {
      await this.type(this.identifierInput, identifier);
    }
    if (password !== null && password !== undefined) {
      await this.type(this.passwordInput, password);
    }
    await this.click(this.submitButton);
  }

  async togglePasswordVisibility() {
    await this.click(this.passwordToggleButton);
  }
}

module.exports = { LoginPage };
