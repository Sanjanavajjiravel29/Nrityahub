'use strict';
const { BasePage, By } = require('./BasePage');

class StudentPages extends BasePage {
  get pageHeading() {
    return By.css('main h1');
  }

  get refreshButton() {
    return By.xpath("//button[contains(., 'Refresh')]");
  }

  async waitHeadingContains(text) {
    await this.waitFor(this.pageHeading);
    await this.driver.wait(async () => {
      try {
        const els = await this.driver.findElements(this.pageHeading);
        if (!els.length) return false;
        const t = await els[0].getText();
        return t.toLowerCase().includes(text.toLowerCase());
      } catch {
        return false;
      }
    }, 15000);
    return this.textOf(this.pageHeading);
  }

  async searchPractice(query) {
    return this.type(By.css('input[placeholder*="Search topic"]'), query);
  }

  async searchReference(query) {
    return this.type(By.css('input[placeholder*="Search title"]'), query);
  }
}

class InstructorPages extends BasePage {
  get pageHeading() {
    return By.css('main h1');
  }

  async waitHeadingContains(text) {
    await this.waitFor(this.pageHeading);
    await this.driver.wait(async () => {
      try {
        const els = await this.driver.findElements(this.pageHeading);
        if (!els.length) return false;
        const t = await els[0].getText();
        return t.toLowerCase().includes(text.toLowerCase());
      } catch {
        return false;
      }
    }, 15000);
    return this.textOf(this.pageHeading);
  }

  async filterAttendanceName(q) {
    return this.type(By.css('input[placeholder*="Search by name"]'), q);
  }
}

class AdminPages extends BasePage {
  get pageHeading() {
    return By.css('main h1');
  }

  async waitHeadingContains(text) {
    await this.waitFor(this.pageHeading);
    await this.driver.wait(async () => {
      try {
        const els = await this.driver.findElements(this.pageHeading);
        if (!els.length) return false;
        const t = await els[0].getText();
        return t.toLowerCase().includes(text.toLowerCase());
      } catch {
        return false;
      }
    }, 15000);
    return this.textOf(this.pageHeading);
  }

  async clickButtonContaining(label) {
    return this.click(By.xpath(`//button[contains(., ${JSON.stringify(label)})]`));
  }
}

class SharedPages extends BasePage {
  get pageHeading() {
    return By.css('main h1');
  }

  async updateProfileBio(newBio) {
    const bioArea = By.css('textarea[placeholder*="Bharatanatyam"]');
    await this.type(bioArea, newBio);
    await this.click(By.xpath("//button[contains(., 'Save Changes') or contains(., 'Save Profile')]"));
  }
}

module.exports = {
  StudentPages,
  InstructorPages,
  AdminPages,
  SharedPages,
};
