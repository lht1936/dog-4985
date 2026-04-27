const app = getApp();

Page({
  data: {
    historyList: [],
    currentPage: 0,
    pageSize: 10,
    hasMore: true,
    isLoading: false,
    showDetail: false,
    currentRecord: null
  },

  onLoad() {
    this.loadHistory();
  },

  onShow() {
    this.setData({
      historyList: [],
      currentPage: 0,
      hasMore: true
    });
    this.loadHistory();
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.isLoading) {
      this.loadHistory();
    }
  },

  loadHistory() {
    if (this.data.isLoading || !this.data.hasMore) {
      return;
    }

    this.setData({
      isLoading: true
    });

    const token = wx.getStorageSync('token');
    if (!token) {
      app.login().then(() => {
        this.loadHistory();
      }).catch(err => {
        this.setData({
          isLoading: false
        });
      });
      return;
    }

    app.request({
      url: '/recognition/history',
      method: 'GET',
      data: {
        page: this.data.currentPage,
        size: this.data.pageSize
      }
    }).then(res => {
      const data = res.data;
      const newList = data.content.map(item => ({
        id: item.id,
        text: item.text,
        status: item.status.toLowerCase(),
        createTime: this.formatTime(item.createTime)
      }));

      this.setData({
        historyList: this.data.historyList.concat(newList),
        currentPage: this.data.currentPage + 1,
        hasMore: !data.last,
        isLoading: false
      });
    }).catch(err => {
      console.error('加载历史记录失败', err);
      this.setData({
        isLoading: false
      });
    });
  },

  viewDetail(e) {
    const id = e.currentTarget.dataset.id;
    const record = this.data.historyList.find(item => item.id === id);
    
    if (record) {
      this.setData({
        showDetail: true,
        currentRecord: record
      });
    }
  },

  closeDetail() {
    this.setData({
      showDetail: false,
      currentRecord: null
    });
  },

  copyDetailText() {
    if (!this.data.currentRecord) {
      return;
    }

    wx.setClipboardData({
      data: this.data.currentRecord.text,
      success: () => {
        wx.showToast({
          title: '已复制',
          icon: 'success'
        });
      }
    });
  },

  formatTime(timeStr) {
    if (!timeStr) {
      return '';
    }
    
    const date = new Date(timeStr);
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hour = date.getHours().toString().padStart(2, '0');
    const minute = date.getMinutes().toString().padStart(2, '0');
    
    return `${month}-${day} ${hour}:${minute}`;
  }
});