'use strict';

class BaseAndroidPage {
  constructor(driver) {
    this.driver = driver;
  }

  byText(text) {
    return `android=new UiSelector().text("${text}")`;
  }

  byTextContains(text) {
    return `android=new UiSelector().textContains("${text}")`;
  }

  byContentDesc(desc) {
    return `~${desc}`;
  }

  async tapText(text) {
    const el = await this.driver.$(this.byText(text));
    await el.waitForDisplayed({ timeout: 10000 });
    await el.click();
  }

  async isTextDisplayed(text) {
    const el = await this.driver.$(this.byTextContains(text));
    return el.isDisplayed();
  }
}

class LoginAndroidPage extends BaseAndroidPage {
  async signIn(identifier, password) {
    const fields = await this.driver.$$('android.widget.EditText');
    if (fields.length >= 2) {
      await fields[0].setValue(identifier);
      await fields[1].setValue(password);
    }
    await this.tapText('Sign in');
  }
}

class StudentAndroidPages extends BaseAndroidPage {
  async openBottomTab(label) {
    await this.tapText(label);
  }

  async openGuidedAdavuLearning() {
    await this.tapText('Guided Adavu Learning');
  }
}

class InstructorAndroidPages extends BaseAndroidPage {
  async openReviewsTab() {
    await this.tapText('Reviews');
  }

  async openBatchesTab() {
    await this.tapText('Batches');
  }
}

class AdminAndroidPages extends BaseAndroidPage {
  async openBatchesTab() {
    await this.tapText('Batches');
  }

  async openFeesTab() {
    await this.tapText('Fees');
  }
}

module.exports = {
  BaseAndroidPage,
  LoginAndroidPage,
  StudentAndroidPages,
  InstructorAndroidPages,
  AdminAndroidPages,
};
