const app = getApp();

Page({
  data: {
    userInfo: null,
    usageInfo: {
      freeUsedCount: 0,
      freeTotalCount: 3,
      adUnlockedCount: 0,
      canUse: true,
      remainingCount: 3
    },
    adConfig: {
      enabled: true,
      imageUrl: '',
      linkUrl: '',
      placeholderText: '广告位占位符'
    }
  },

  onLoad() {
    this.loadUserInfo();
    this.loadUsageInfo();
    this.loadAdConfig();
  },

  onShow() {
    this.loadUserInfo();
    this.loadUsageInfo();
  },

  loadUserInfo() {
    const userInfo = app.globalData.userInfo || wx.getStorageSync('userInfo');
    this.setData({
      userInfo: userInfo
    });
  },

  loadUsageInfo() {
    const token = wx.getStorageSync('token');
    if (!token) {
      return;
    }

    app.request({
      url: '/recognition/usage',
      method: 'GET'
    }).then(res => {
      this.setData({
        usageInfo: res.data
      });
    }).catch(err => {
      console.error('获取使用信息失败', err);
    });
  },

  loadAdConfig() {
    const adConfig = app.globalData.adConfig;
    if (adConfig) {
      this.setData({
        adConfig: adConfig
      });
    }
  },

  goToHistory() {
    wx.switchTab({
      url: '/pages/history/history'
    });
  },

  getMoreChance() {
    this.watchAd();
  },

  watchAd() {
    if (this.data.adConfig.linkUrl) {
      wx.navigateToMiniProgram({
        appId: this.data.adConfig.linkUrl,
        fail: (err) => {
          console.error('跳转小程序失败', err);
          this.mockWatchAd();
        }
      });
    } else {
      this.mockWatchAd();
    }
  },

  mockWatchAd() {
    wx.showLoading({
      title: '加载广告中...'
    });

    setTimeout(() => {
      wx.hideLoading();
      
      wx.showModal({
        title: '广告观看完成',
        content: '恭喜您获得额外的识别次数！',
        showCancel: false,
        success: () => {
          app.request({
            url: '/ad/watch',
            method: 'POST'
          }).then(() => {
            this.loadUsageInfo();
          });
        }
      });
    }, 2000);
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('token');
          wx.removeStorageSync('userInfo');
          app.globalData.token = null;
          app.globalData.userInfo = null;
          this.setData({
            userInfo: null
          });
          wx.showToast({
            title: '已退出登录',
            icon: 'success'
          });
        }
      }
    });
  }
});