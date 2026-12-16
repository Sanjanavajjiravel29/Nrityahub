'use strict';
const { BasePage, By } = require('./BasePage');

class AppShellPage extends BasePage {
  get mobileMenuBtn() {
    return By.css('button[aria-label="Open navigation menu"]');
  }

  get notificationsLink() {
    return By.css('a[href="/notifications"]');
  }

  get profileLink() {
    return By.css('a[href="/profile"]');
  }

  navLink(routePath) {
    return By.css(`a[href="${routePath}"]`);
  }

  get logoutTrigger() {
    return By.css('aside button[aria-label="Log out"], aside button[title="Log out"], button[aria-label="Log out"]');
  }

  get confirmLogoutButton() {
    return By.xpath("//div[@role='dialog']//button[contains(., 'Log out') or contains(., 'Sign out')]");
  }

  async navigateSidebar(routePath) {
    await this.click(this.navLink(routePath));
    await this.waitUrlContains(routePath);
    await this.driver.sleep(120);
  }

  async logoutViaDialog() {
    await this.click(this.logoutTrigger);
    await this.click(this.confirmLogoutButton);
    await this.waitUrlContains('/login');
  }
}

module.exports = { AppShellPage };
