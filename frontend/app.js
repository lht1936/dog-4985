App({
  globalData: {
    userInfo: null,
    token: null,
    baseUrl: 'http://localhost:8080/api'
  },

  onLaunch() {
    this.checkLogin();
    this.loadAdConfig();
  },

  checkLogin() {
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');
    
    if (token && userInfo) {
      this.globalData.token = token;
      this.globalData.userInfo = userInfo;
    }
  },

  login() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: (res) => {
          if (res.code) {
            wx.request({
              url: this.globalData.baseUrl + '/auth/login',
              method: 'POST',
              data: {
                code: res.code
              },
              success: (response) => {
                if (response.data.code === 200) {
                  const data = response.data.data;
                  this.globalData.token = data.token;
                  this.globalData.userInfo = {
                    id: data.id,
                    nickname: data.nickname,
                    avatarUrl: data.avatarUrl
                  };
                  wx.setStorageSync('token', data.token);
                  wx.setStorageSync('userInfo', this.globalData.userInfo);
                  resolve(this.globalData.userInfo);
                } else {
                  reject(new Error(response.data.message));
                }
              },
              fail: (error) => {
                reject(error);
              }
            });
          } else {
            reject(new Error('登录失败'));
          }
        },
        fail: (error) => {
          reject(error);
        }
      });
    });
  },

  loadAdConfig() {
    wx.request({
      url: this.globalData.baseUrl + '/ad/config',
      method: 'GET',
      success: (res) => {
        if (res.data.code === 200) {
          this.globalData.adConfig = res.data.data;
        }
      }
    });
  },

  request(options) {
    return new Promise((resolve, reject) => {
      const token = this.globalData.token || wx.getStorageSync('token');
      
      wx.request({
        url: this.globalData.baseUrl + options.url,
        method: options.method || 'GET',
        data: options.data,
        header: {
          'Authorization': token ? 'Bearer ' + token : '',
          'Content-Type': options.contentType || 'application/json'
        },
        success: (res) => {
          if (res.data.code === 200) {
            resolve(res.data);
          } else if (res.data.code === 401) {
            this.login().then(() => {
              this.request(options).then(resolve).catch(reject);
            }).catch(reject);
          } else {
            reject(new Error(res.data.message));
          }
        },
        fail: (error) => {
          reject(error);
        }
      });
    });
  }
});