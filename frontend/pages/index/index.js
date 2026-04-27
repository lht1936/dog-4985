const app = getApp();

Page({
  data: {
    isRecording: false,
    isUploading: false,
    recordDuration: 0,
    recordTimer: null,
    recognizedText: '',
    resultStatus: '',
    resultStatusText: '',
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
    this.loadUsageInfo();
    this.loadAdConfig();
  },

  onShow() {
    this.loadUsageInfo();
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

  toggleRecord() {
    if (this.data.isRecording) {
      this.stopRecord();
    } else {
      this.startRecord();
    }
  },

  startRecord() {
    if (!this.data.usageInfo.canUse && !this.data.isAdUnlocked) {
      wx.showModal({
        title: '提示',
        content: '今日免费次数已用完，是否观看广告获取更多机会？',
        confirmText: '看广告',
        success: (res) => {
          if (res.confirm) {
            this.watchAd();
          }
        }
      });
      return;
    }

    const token = wx.getStorageSync('token');
    if (!token) {
      app.login().then(() => {
        this.startRecord();
      }).catch(err => {
        wx.showToast({
          title: '登录失败',
          icon: 'none'
        });
      });
      return;
    }

    wx.getRecorderManager().onStart(() => {
      console.log('开始录音');
      this.setData({
        isRecording: true,
        recordDuration: 0
      });
      
      const timer = setInterval(() => {
        this.setData({
          recordDuration: this.data.recordDuration + 1
        });
      }, 1000);
      
      this.setData({
        recordTimer: timer
      });
    });

    wx.getRecorderManager().onStop((res) => {
      console.log('录音结束', res.tempFilePath);
      if (this.data.recordTimer) {
        clearInterval(this.data.recordTimer);
      }
      this.setData({
        isRecording: false,
        recordTimer: null
      });
      this.uploadAndRecognize(res.tempFilePath);
    });

    wx.getRecorderManager().start({
      format: 'mp3',
      sampleRate: 16000,
      numberOfChannels: 1,
      encodeBitRate: 96000
    });
  },

  stopRecord() {
    wx.getRecorderManager().stop();
  },

  uploadAndRecognize(filePath) {
    this.setData({
      isUploading: true
    });

    wx.showLoading({
      title: '正在识别...',
      mask: true
    });

    const token = wx.getStorageSync('token');
    const isAdUnlocked = this.data.isAdUnlocked;

    wx.uploadFile({
      url: app.globalData.baseUrl + '/recognition/upload',
      filePath: filePath,
      name: 'audio',
      header: {
        'Authorization': 'Bearer ' + token
      },
      formData: {
        isAdUnlocked: isAdUnlocked ? 'true' : 'false'
      },
      success: (res) => {
        const data = JSON.parse(res.data);
        if (data.code === 200) {
          this.setData({
            recognizedText: data.data.text,
            resultStatus: data.data.status.toLowerCase(),
            resultStatusText: data.data.status === 'SUCCESS' ? '识别成功' : '识别失败',
            isAdUnlocked: false
          });
          this.loadUsageInfo();
        } else {
          wx.showToast({
            title: data.message,
            icon: 'none'
          });
          this.setData({
            resultStatus: 'failed',
            resultStatusText: '识别失败'
          });
        }
      },
      fail: (err) => {
        console.error('上传失败', err);
        wx.showToast({
          title: '上传失败',
          icon: 'none'
        });
        this.setData({
          resultStatus: 'failed',
          resultStatusText: '识别失败'
        });
      },
      complete: () => {
        wx.hideLoading();
        this.setData({
          isUploading: false
        });
      }
    });
  },

  copyResult() {
    wx.setClipboardData({
      data: this.data.recognizedText,
      success: () => {
        wx.showToast({
          title: '已复制',
          icon: 'success'
        });
      }
    });
  },

  reRecord() {
    this.setData({
      recognizedText: '',
      resultStatus: '',
      resultStatusText: ''
    });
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
          this.setData({
            isAdUnlocked: true
          });
          app.request({
            url: '/ad/watch',
            method: 'POST'
          }).then(() => {
            this.loadUsageInfo();
          });
        }
      });
    }, 2000);
  }
});