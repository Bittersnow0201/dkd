<style lang="scss" scoped>
  // 左边部分
  .home-card {
    width: 390px;
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    // 今日/今周总收入
    .card-top {
      width: 100%;
      height: 178px;
      background: linear-gradient(166deg,rgba(255,144,144,1) 5%, rgba(255,87,87,1) 98%);
      // background-color: #ffffff;
      box-shadow: 0px 3px 24px 0px rgba(0,0,0,0.15);
    }
    .card-top, .card-bottom {
      overflow: hidden;
      position: relative;
      .img-top {
        position: absolute;
        top: 0;
        left: 0;
        width: 142px;
      }
      .img-bottom {
        position: absolute;
        right: 0;
        bottom: 0;
        width: 122px;
      }
      // 距离参考这个，下边card
      .income {
        margin-top: 26px;
        width: 100%;
        height: 80px;
        display: flex;
        .income-left, .income-right {
          flex: 1;
          h2 {
            margin: 0;
            font-size: 14px;
            font-family: PingFangSC, PingFangSC-Regular;
            font-weight: 400;
            color: #ffffff;
            margin-left: 40px;
          }
          p {
            margin: 0;
            margin-top: 10px;
            margin-left: 40px;
            .money {
              font-size: 30px;
              font-family: PingFangSC, PingFangSC-Semibold;
              font-weight: 600;
              color: #ffffff;
            }
            .company {
              margin-left: 8px;
              font-size: 14px;
              font-family: PingFangSC, PingFangSC-Regular;
              font-weight: 400;
              color: #ffffff;
            }
          }
        }
        .income-right {
          flex: 1;
        }
      }
      .percent {
        width: 100%;
        height: 40px;
        margin-top: 15px;
        // margin-left: 28px;
        // 改变下部分百分比对齐位置
        padding-left: 40px;
        box-sizing: border-box;
        overflow: hidden;
        h3 {
          margin: 0;
          img {
            width: 8px;
            height: 13px;
            vertical-align: middle;
            margin-right: 4px;
            margin-bottom: 2px;
          }
          .percent-span {
            font-size: 14px;
            font-family: PingFangSC, PingFangSC-Semibold;
            font-weight: 400;
            color: #ffffff;
            display: inline-block;
            padding-top: 10px;
          }
          .second-span {
            font-size: 14px;
            font-family: PingFangSC, PingFangSC-Regular;
            font-weight: 400;
            text-align: left;
            color: #ffffff;
            margin-left: 25px;
          }
        }
      }
    }
    // 今日/今周订单数
    .card-bottom {
      position: relative;
      width: 100%;
      height: 178px;
      // background: linear-gradient(166deg,#3b447b 5%, #2e3564 36%, #191e41 98%);
      // background: linear-gradient(166deg,#3b447b 5%, #2e3564 36%, #2e3564 98%);
      background: linear-gradient(166deg, #8596F6, #4849CD 100%);
      box-shadow: 0px 3px 24px 0px rgba(0,0,0,0.15);
    }

    ::v-deep .iconfont {
      color: #fff;
    }
  }
</style>

## 操作步骤
1. 删除冲突标记 `<<<<<<< dev` / `=======` / `>>>>>>> 哈希`
2. 保留 `::v-deep .iconfont { color: #fff; }` 这行代码
3. 保存文件，完成冲突解决
